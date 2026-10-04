package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeColor;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeType;
import dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.effect.BssStackableEffectContainer;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.PollenCalculation;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.PatchUtil;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.PlayerPositions;
import dev.matswuuu.simulator.beeswarm.util.SafeScheduler;
import dev.matswuuu.simulator.beeswarm.utils.CalculationUtil;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.Stat;
import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * Spawning flames, and the sweep that makes each one pay. The monolith's
 * {@code dev.matswuuu.beeswarm.flame.FlameService}, whole: registry, both spawn paths, the
 * per-second {@code tick} and its two halves.
 *
 * <h2>What a flame does, in one paragraph</h2>
 *
 * <p>A flame sits on one flower for four seconds. Once a second it takes pollen from every flower
 * within its {@code patches-collect} disc, priced at {@code pollenPerColor} for that flower's
 * colour and scaled by {@code FLAME_POLLEN}, its own {@code multiplier} and the owner's
 * {@code double_pollen} perk — and if its owner is standing within two blocks squared of it, it
 * stacks a {@code flame-heat} effect on them. <b>Both halves of that are server-side and neither
 * needs a client</b>, which is what separates this slice from the token slice: there, the state was
 * a position and a flight and nothing could act on it without the rendering.
 *
 * <h2>The two spawn paths, and the multiplier that tells them apart</h2>
 *
 * <ol>
 *   <li><b>By a bee gathering</b> — {@link #spawnFlame(BeeSwarmPlayer, int, FieldPosition)} — the
 *       monolith's {@code spawnFlame(User, Bee, Location)}. Its gate is the gathering bee's type
 *       carrying {@code GATHERING_FLAME}, its multiplier is {@code beeLevel ×
 *       beeLevelMultiplier}, and its producer is
 *       {@link dev.matswuuu.simulator.beeswarm.bee.GatheredBee}.</li>
 *   <li><b>By the player collecting pollen</b> — {@link #spawnFlame(BeeSwarmPlayer, FieldPosition)} —
 *       the monolith's {@code spawnFlame(User, Location)}, whose multiplier sums
 *       {@link FlameConfiguration#getRedBeeMultiplier()} over <b>every RED bee the player owns</b>
 *       rather than over the one bee that gathered. Its gate is the <em>player</em> holding the
 *       {@code GATHERING_FLAME} passive, and its producer is
 *       {@link FlameCollectPollenListener} on {@link dev.matswuuu.simulator.beeswarm.user.PollenCollection}.</li>
 * </ol>
 *
 * <p>Both are ported and both are wired. The second one was refused by three consecutive slices —
 * its only producer was a {@code PlayerCollectPollenEvent} listener, and that event was fired from
 * inside {@link PollenManager#collectPollen}, in the frozen {@code user/} package, on the
 * pollen-and-money path. {@link PollenManager} now fires the notification as a flattened
 * {@link java.util.function.Consumer} at the monolith's exact line, which is what unblocked it; see
 * that class and {@link dev.matswuuu.simulator.beeswarm.user.PollenCollection}.
 *
 * <p><b>The LRU key is one flame per owner per block, so the two paths replace one another</b>
 * rather than stacking. That was the monolith's {@code Cache.put} and it is the reason a player who
 * both has the passive and owns a {@code fire} bee gets one flame per block and not two.
 *
 *
 * <h2>The registry is a 1000-entry LRU, not a Guava cache</h2>
 *
 * <p>The monolith's {@code CacheBuilder.newBuilder().maximumSize(1000).build()} is a size-bounded
 * cache whose eviction is recency-ordered. Guava is not on this module's classpath and adding it
 * for one map would be a dependency decision this slice should not make, so the bound and the
 * ordering are reproduced by a {@link LinkedHashMap} in access order with a
 * {@code removeEldestEntry} that drops past 1000. The key is the monolith's partition —
 * <b>one flame per owner per block</b> — so a second flame on the same flower replaces the first
 * rather than doubling its output, which is what {@code active.put} did.
 *
 * <h2>The sweep's order is the monolith's, and one of its three steps is a final payment</h2>
 *
 * <p>Per flame, in this order: a logged-out owner <b>drops it and pays nothing</b>; otherwise it
 * collects, then gives heat, and <em>then</em> is removed if {@code now > removeTime}. So a flame
 * pays for one last collection on the pass it dies, and an owner who logged out mid-life gets
 * nothing further — both deliberate, both the monolith's, and both pinned.
 *
 * <h2>Two seams, and why two</h2>
 *
 * <p>{@code playerLookup} answers "who is this flame's owner" and {@link PlayerPositions} answers
 * "where are they standing". They are the same question asked twice because
 * {@code SimulatorPlayer.getPlayer()} goes through {@code Bukkit}, which a test cannot call, and the
 * platform's {@code SimulatorPlayerService} has no online-player accessor at all. A disagreement
 * between them — one says gone, the other says present — is the quit race that
 * {@code ServerBeeGatherHandler} already treats as a normal outcome, and neither branch throws.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code SpawnFlamesPayload} and its {@code sendData}.</b> The payload carried the
 *       positions and removal times of the flames that were just spawned, and its only reader is
 *       {@code beeswarm-mod-mob}'s {@code SpawnFlamesPayloadListener}, a client particle renderer.
 *       This repository's {@code mod} module is a twelve-line entrypoint and there is no
 *       {@code GameObject}, {@code ModelDisplay} or {@code TextureDisplay} that could carry a flame
 *       honestly: the monolith's flame was drawn from
 *       {@code resources/textures/passive/gathering_flame.png} plus a client-side particle system,
 *       neither of which this repository ships, and the platform's only channel for a world display
 *       is {@code sim:add-vis-objects}, which no client here listens for. <b>The payload is inert
 *       and nothing replaces it.</b> {@code BssChannel.FLAME_SPAWN} already exists and is not sent;
 *       the flame wiring test pins both halves of that.</li>
 *   <li><b>{@code EffectStartEvent}.</b> The monolith fired it from {@code startEffect} so that
 *       eleven listeners could react; there is no event bus here and {@code BssEffectService.start}
 *       is the direct call. See that class's own list of the eleven.</li>
 *   <li><b>{@code localizedName}.</b> No i18n layer; see {@link FlameHeatProperties}.</li>
 *   <li><b>The player path's {@code redBeeMultiplier} and {@code giftedRedBeeMultiplier} are now
 *       read</b>, by {@link #spawnFlame(BeeSwarmPlayer, FieldPosition)} — which is what
 *       {@link FlameCollectPollenListener} calls. They were carried for three slices with no reader,
 *       and the reader is the listener this slice wires. The gifted term is still inert: see
 *       {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()}.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #tick()} writes {@code FlowerBlock.value} through {@link PollenManager}, mutates a
 * player's effect map through {@link BssEffectService} and drops the player's stat cache. It is a
 * Bukkit repeating task, scheduled through {@link SafeScheduler} in
 * {@code BeeSwarmSimulatorModule.postInit()} at {@link #PERIOD_TICKS}. Never from the injected
 * {@code executor}, which is a virtual-thread pool for I/O and database writes.
 */
@Slf4j
public class FlameService {

    /** {@link SafeScheduler}'s task name. */
    public static final String TASK_NAME = "beeswarm-flame-sweep";

    /**
     * Twenty ticks — one second, and the monolith's {@code @Scheduled(fixedRate = 1,
     * TimeUnit.SECONDS)} on {@code FlameService.tick}, verbatim.
     *
     * <p>A flame's whole life is four seconds, so it is serviced on four of these and then removed
     * on the fifth. {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleService} is the same shape at
     * ten ticks.
     */
    public static final long PERIOD_TICKS = 20L;

    /**
     * The monolith's {@code playerLocation.distanceSquared(flameLocation) > 2}, verbatim.
     *
     * <p>Two blocks <em>squared</em> — so a player one block away horizontally is inside it and one
     * and a half is not — and it is compared against the flame's block position, exactly as the
     * monolith compared it against the {@code Location} it was spawned with.
     */
    public static final double HEAT_RADIUS_SQUARED = 2.0D;

    /**
     * The monolith's {@code CacheBuilder.maximumSize(1000)}, reproduced. See the class comment.
     *
     * <p>Not a tuning value. It is the ceiling on how many flames exist at once across the whole
     * server, and raising it changes nothing a player sees except how long the last flame survives
     * under a pathological spawn rate.
     */
    public static final int MAX_FLAMES = 1000;

    private final FieldService fieldService;
    private final PollenManager pollenManager;
    private final BssEffectService effectService;
    private final ConfigSupplier<FlameConfiguration> configuration;
    private final ConfigSupplier<BssBeeTypeConfig> beeTypes;
    private final Function<UUID, BeeSwarmPlayer> playerLookup;
    private final PlayerPositions positions;
    private final LongSupplier clock;

    /**
     * @param configuration read per call, so a {@code /sim reload} reaches the next spawn
     * @param beeTypes      the catalogue {@link #spawnFlame(BeeSwarmPlayer, FieldPosition)} resolves a
     *                      RED bee through, and a supplier rather than a bound bean for
     *                      {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s reason. It is
     *                      the <b>eighth</b> argument, which is one more than this file wanted, and
     *                      it is recorded here rather than left for the next reader to count
     */
    public FlameService(FieldService fieldService,
                        PollenManager pollenManager,
                        BssEffectService effectService,
                        ConfigSupplier<FlameConfiguration> configuration,
                        ConfigSupplier<BssBeeTypeConfig> beeTypes,
                        Function<UUID, BeeSwarmPlayer> playerLookup,
                        PlayerPositions positions,
                        LongSupplier clock) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.pollenManager = Objects.requireNonNull(pollenManager, "pollenManager");
        this.effectService = Objects.requireNonNull(effectService, "effectService");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.beeTypes = Objects.requireNonNull(beeTypes, "beeTypes");
        this.playerLookup = Objects.requireNonNull(playerLookup, "playerLookup");
        this.positions = Objects.requireNonNull(positions, "positions");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * The monolith's {@code getKey}: one flame per owner per block.
     *
     * <p>The monolith used {@code Location.toBlockKey()}, a packed {@code long} this platform does
     * not have. {@link FieldPosition} already <em>is</em> the block key, so the same partition is
     * available by writing its four components out. A flame's two spawn paths can therefore
     * replace one another across sources, which is what the monolith's {@code Cache.put} did.
     */
    private final Map<String, Flame> flames = new LinkedHashMap<>(16, 0.75F, true) {

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Flame> eldest) {
            return size() > MAX_FLAMES;
        }

    };

    /**
     * The monolith's {@code lifetimeMultiplier}, defaulted to {@code 1} and <b>written by nothing
     * here</b>.
     *
     * <p><b>It now has no writer at all, and that is the removal's whole effect here.</b> Its one
     * writer in the monolith was {@code DraughtPhenomenonHandler}, reading
     * {@code beeswarm.phenomenon.draught.flame-lifetime-multiplier}, and that handler was the ONLY
     * thing in this repository that ever wrote it. The phenomenon system has since been removed
     * outright, so the field is back to being written by nothing outside
     * {@code FlameServiceTest} — which is exactly the state the flame slice shipped in, and the
     * state {@link #setLifetimeMultiplier(double)} and its own test still hold. The identical pair
     * on the bubble side is {@code BubbleService.spawnProbabilityMultiplier}, which lost its writer
     * the same way.
     *
     * <p>Non-negative is <b>not</b> asserted, because the monolith did not: the multiplier scales a
     * flame's lifetime, so a value above one must be allowed. A value below zero would stamp a
     * flame already past its removal time, which the sweep then services once and drops — the
     * monolith's behaviour for the same input.
     */
    private double lifetimeMultiplier = 1.0D;

    /**
     * The monolith's {@code setLifetimeMultiplier}. <b>Nothing in {@code src/main} calls it
     * any more</b> — its only production caller was the draught handler — so a flame's lifetime
     * multiplier is {@code 1} for the whole life of the server. Kept because it is this service's
     * own API and {@code FlameServiceTest} still drives it, not because something reaches it.
     *
     * @see #lifetimeMultiplier
     */
    public void setLifetimeMultiplier(double lifetimeMultiplier) {
        this.lifetimeMultiplier = lifetimeMultiplier;
    }

    /** The multiplier a draught would be writing. Exposed so a test can assert it reached a spawn. */
    public double getLifetimeMultiplier() {
        return this.lifetimeMultiplier;
    }

    /**
     * The chance an eligible bee gathering spawns a flame: the monolith's
     * {@code getGatherSpawnProbability}, read bare.
     *
     * <p>The roll is the caller's, because that is where the monolith's was —
     * {@code RandomUtils.nextDouble(0, 1) <= flameService.getGatherSpawnProbability()} lives in the
     * listener, not the service — and because a service that rolled for itself could not be tested
     * without a seeded {@link java.util.Random}.
     */
    public double getGatherSpawnProbability() {
        return config().getGatherSpawnProbability();
    }

    // ------------------------------------------------------------------ spawning

    /**
     * Spawns a flame at {@code position} for {@code owner}, worth
     * {@code theGatheringBee'sLevel × beeLevelMultiplier}.
     *
     * <p>The monolith's {@code spawnFlame(User user, Bee bee, Location location)}. The bee's level
     * comes from {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee}, which is the same
     * {@code getLevel()} the hive and the gather amount are priced at, rather than a second copy of
     * {@code BeeUtil.getBeeLevel} and the clamp that goes with it.
     *
     * @param beeIndex the gathering bee's index in {@link BeeSwarmPlayer#getBees()} — the same
     *                 index {@code ServerBeeGatherHandler.gather} is given
     * @return the flame now in the registry, or {@code null} when {@code beeIndex} names no bee.
     *         That is the monolith's {@code IndexOutOfBoundsException} turned into an answer, for
     *         the reason {@code CollectedToken}'s nullable bee has the same shape: a roster can
     *         shrink between the tick that chose a bee and the tick that delivered it, and an
     *         exception out of a sweep is a permanently cancelled task.
     */
    public Flame spawnFlame(BeeSwarmPlayer owner, int beeIndex, FieldPosition position) {
        BeeSwarmPlayer.BeeEntry bee = entry(owner, beeIndex);
        if (bee == null) {
            return null;
        }
        FlameConfiguration config = config();
        double multiplier = new dev.matswuuu.simulator.beeswarm.bee.ServerBee(bee).getLevel()
                * config.getBeeLevelMultiplier();
        return put(owner, position, multiplier, config);
    }

    /**
     * Spawns a flame at {@code position} for {@code owner}, worth
     * {@code redBeeMultiplier per RED bee the player owns}.
     *
     * <p>The monolith's {@code spawnFlame(User gamePlayer, Location location)}, body for body:
     *
     * <pre>{@code
     *   var multiplier = 0D;
     *   for (var bee : gamePlayer.getBees().getNotNullBees()) {
     *       if (bee.getBeeType().getColor() != Bee.Color.RED) continue;
     *       multiplier += bee.isGifted()
     *           ? flameConfiguration.getGiftedRedBeeMultiplier()
     *           : flameConfiguration.getRedBeeMultiplier();
     *   }
     * }</pre>
     *
     * <p><b>This is a different flame from {@link #spawnFlame(BeeSwarmPlayer, int, FieldPosition)}
     * and the difference is the multiplier's source, not its size.</b> The bee path prices a flame
     * off the one bee that gathered; this one prices it off <em>every</em> RED bee the player owns,
     * so a player with six of them collects a flame worth six times as much from a single flower.
     * That is the monolith's split and it is asserted from both ends — see
     * {@code FlameCollectPollenListenerTest}.
     *
     * <h2>Why this needs the bee catalogue, and why that is one more constructor argument</h2>
     *
     * <p>{@code bee.getBeeType().getColor()} is a lookup by the {@code type} string a
     * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry} holds, so answering it
     * needs {@link dev.matswuuu.simulator.beeswarm.bee.config.BssBeeTypeConfig}. The rule is
     * <b>kept in the service</b> rather than pushed into the listener, because that is where the
     * monolith had it and because moving it out would make the caller responsible for a number the
     * config owns. The cost is an eighth argument, which is more than this file wanted; see the
     * class comment's note about {@code playerLookup} and {@link PlayerPositions} being the same
     * question asked twice, and treat this as a third such seam rather than a new kind of one.
     *
     * <p>Read through {@link #beeTypes()} per call, not from a captured bean, for
     * {@link dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts}'s reason: a
     * {@code /sim reload} rebinds the prefix into a fresh instance and a field would keep pointing at
     * the pre-reload catalogue.
     *
     * <h2>The gift term is read and never applied</h2>
     *
     * <p>{@code giftedRedBeeMultiplier} is the monolith's and it is in the shipped
     * {@code configs/flame.yml}. {@link dev.matswuuu.simulator.beeswarm.bee.ServerBee#isGifted()} is
     * a constant {@code false} — {@code BeeEntry} has no {@code gifted} field — so every RED bee
     * contributes {@link FlameConfiguration#getRedBeeMultiplier()}. The arithmetic is complete so
     * that the gifting wave changes one line here and nothing else. This is the same inert term
     * {@link #spawnFlame(BeeSwarmPlayer, int, FieldPosition)}'s bubble sibling already carries.
     *
     * <h2>A bee naming a species the catalogue has lost throws, and that is the monolith's too</h2>
     *
     * <p>{@code requireByName} raises rather than answering "not red", exactly as
     * {@link dev.matswuuu.simulator.beeswarm.flame.FlameGatherListener} documents: a saved bee naming
     * a species the catalogue has lost is a defect worth naming. It is reached from the passive
     * sweep's per-player guard and from {@link #tick()}'s own scheduler guard, so the cost is the
     * tick rather than the task.
     *
     * @return the flame now in the registry. Never {@code null} on this path — there is no index to
     *         fail — and a zero-multiplier flame is still spawned, because the monolith spawned one
     *         and a player with no RED bee and the passive would otherwise collect nothing at all
     *         for holding it
     */
    public Flame spawnFlame(BeeSwarmPlayer owner, FieldPosition position) {
        FlameConfiguration config = config();
        double multiplier = 0D;
        for (dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry bee : owner.getBees()) {
            if (bee == null) {
                // `getNotNullBees()` in the monolith. Nothing here can produce a null entry - the
                // document's read loop dereferences every entry before it adds one - and this is
                // carried anyway because the cost is one comparison and the alternative is a rule
                // about an invariant held three packages away.
                continue;
            }
            if (beeType(bee).getColor() != BssBeeColor.RED) {
                continue;
            }
            multiplier += new dev.matswuuu.simulator.beeswarm.bee.ServerBee(bee).isGifted()
                    ? config.getGiftedRedBeeMultiplier()
                    : config.getRedBeeMultiplier();
        }
        return put(owner, position, multiplier, config);
    }

    /** The catalogue as it is <em>now</em>, for {@link #spawnFlame(BeeSwarmPlayer, FieldPosition)}'s reason. */
    private BssBeeTypeConfig beeTypes() {
        return this.beeTypes.get();
    }

    /** The species this bee is, or a loud failure. {@link #spawnFlame}'s contract says why. */
    private BssBeeType beeType(BeeSwarmPlayer.BeeEntry bee) {
        return beeTypes().requireByName(bee.getType());
    }

    private Flame put(BeeSwarmPlayer owner, FieldPosition position, double multiplier,
                      FlameConfiguration config) {
        Flame flame = new Flame(owner.getId(), position, multiplier,
                surroundingFlowers(config, position),
                clock.getAsLong() + (long) (config.getLifetime().toMillis() * this.lifetimeMultiplier));
        this.flames.put(key(flame), flame);
        return flame;
    }

    /**
     * The flowers {@code patches} covers around {@code centre} — the monolith's
     * {@code getFlowerBlocks(Location)}, which was
     * {@code fieldService.getFlowerBlocks0(PatchUtil.getSurroundingPatches(patches, location.getBlock()))}.
     *
     * <p>Resolved <b>once, at spawn</b>, and held on the {@link Flame}. That is the monolith's shape
     * and it has a consequence worth naming: a flower that was outside the disc when the flame
     * spawned is never collected from even if the flower's own state changes, and a flower that has
     * since been emptied is still visited (and skipped by {@code !hasFlower()}). Re-resolving every
     * second would be a different rule, not a tidier one.
     *
     * <p>Identity-deduplicated, because {@code FlowerBlock} has no {@code equals}: the four extra
     * axis neighbours {@link PatchUtil} appends for a non-square count can name a block the disc
     * already covered, and the monolith's {@code Collectors.toSet()} deduplicated by identity too.
     */
    private Collection<FlowerBlock> surroundingFlowers(FlameConfiguration config,
                                                       FieldPosition centre) {
        Set<FlowerBlock> flowers = new LinkedHashSet<>();
        for (FieldPosition position : PatchUtil.surroundingPatches(config.getPatchesCollect(), centre)) {
            FlowerBlock flower = this.fieldService.getFlowerBlock(position);
            if (flower != null) {
                flowers.add(flower);
            }
        }
        return flowers;
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One flame sweep: the monolith's {@code @Scheduled tick}, body for body.
     *
     * @return how many flowers were collected from, which is what {@code FlameServiceTest} asserts
     *         and what makes the mutation guards non-vacuous. <b>Not</b> the number of flames
     *         removed: that is {@link #activeCount()} before and after.
     */
    public int tick() {
        long now = this.clock.getAsLong();
        int collected = 0;
        for (Map.Entry<String, Flame> entry : List.copyOf(this.flames.entrySet())) {
            Flame flame = entry.getValue();
            BeeSwarmPlayer owner = this.playerLookup.apply(flame.playerId());
            if (owner == null) {
                // GamePlayerUtil.getGamePlayer returning nothing: the owner logged out. Drop the
                // flame and pay nothing - the monolith's `if (gamePlayer == null) return true`.
                this.flames.remove(entry.getKey());
                continue;
            }
            collected += collectPollen(owner, flame);
            giveHeat(owner, flame);
            // Removal LAST, so the pass that retires a flame is also the pass that pays it.
            if (now > flame.removeTime()) {
                this.flames.remove(entry.getKey());
            }
        }
        return collected;
    }

    /**
     * Takes pollen from every flower the flame holds. The monolith's {@code collectPollen}, and its
     * two guards in the same order:
     *
     * <pre>{@code
     *   if (!flowerBlock.hasFlower()) continue;
     *   calculation.setFunction(_ -> calculate(user, {}, [FLAME_POLLEN],
     *                                           [flame.multiplier(), doublePollen ? 4 : 1], pollen));
     *   calculation.setInstantStats(INSTANT_FLAME_CONVERSION);
     *   pollenManager.collectPollen(user, flowerBlock, PASSIVE_ABILITY, calculation);
     * }</pre>
     *
     * <p>{@code PollenSource.PASSIVE_ABILITY} verbatim, which matters: {@code PollenManager}
     * exempts only {@code PollenSource.BEE} from the barren-flower refusal, so a flame collection
     * from an emptied flower is refused rather than paid — the {@code hasFlower()} guard is
     * therefore belt and braces, exactly as it was in the monolith.
     *
     * @return how many flowers were attempted, so the return value is a count of work rather than
     *         a count of pollen (which only {@code PollenManager} knows, and which is zero for a
     *         flower whose conversion took all of it)
     */
    private int collectPollen(BeeSwarmPlayer owner, Flame flame) {
        int attempted = 0;
        for (FlowerBlock flower : flame.flowerBlocks()) {
            if (!flower.hasFlower()) {
                continue;
            }
            Integer pollenPerColor = pollenPer(flower.getColor());
            if (pollenPerColor == null) {
                continue;
            }
            PollenCalculation calculation = new PollenCalculation()
                    .withFunction(_ -> tripValue(owner, flame, pollenPerColor))
                    .withInstantStats(BeeStatNames.instantConversion(PollenColor.FLAME));
            this.pollenManager.collectPollen(owner, flower, PollenSource.PASSIVE_ABILITY, calculation);
            attempted++;
        }
        return attempted;
    }

    /**
     * What one collection is worth, and the four multipliers in the monolith's order:
     * {@code pollenPerColor × FLAME_POLLEN × flame.multiplier × doublePollenPerk}, floored at zero.
     *
     * <p>{@link BeeStatNames#pollen(PollenColor) FLAME_POLLEN} is read through
     * {@code StatHolder.calculate}, which is {@code value × Π getStatValue(name)} — the same
     * arithmetic as the monolith's {@code for (statName : gamePlayerStats) value *= statMap
     * .getValue(statName)}. The floor at zero is the monolith's {@code CalculationUtil.calculate}
     * epilogue, and it is reachable: nothing stops a {@code FLAME_POLLEN} buff being negative.
     *
     * <p>The {@code 1} branch of the perk multiplier is kept as a multiplication rather than
     * skipped, for {@code ServerBeeGatherHandler}'s reason: it is exact rather than approximate, and
     * it keeps the perk visible in the arithmetic instead of absent from it.
     */
    private double tripValue(BeeSwarmPlayer owner, Flame flame, int pollenPerColor) {
        BigNumber value = owner.calculate(new BigNumber(pollenPerColor),
                BeeStatNames.pollen(PollenColor.FLAME));
        value = CalculationUtil.applyMultipliers(value,
                List.of(flame.multiplier(), BssPerk.doublePollenMultiplier(owner)));
        return Math.max(0D, value.toDouble());
    }

    /**
     * What the config says a flower of this colour is worth here, or {@code null} when it says
     * nothing.
     *
     * <p><b>{@code null} is a refusal, not a zero, and that is a deliberate divergence.</b> The
     * monolith's {@code Map.get(...)} returned {@code null} into a lambda whose body took a
     * {@code double}, so an undeclared colour threw {@code NullPointerException} from inside a
     * {@code @Scheduled} method — which Spring logs once and Bukkit would treat as a dead task. Here
     * the flower is skipped, so one undeclared colour costs that flower and nothing else.
     *
     * <p>Unreachable with the shipped files: {@code field.yml} grows {@code WHITE}, {@code RED} and
     * {@code BLUE} only, and both shipped maps declare all three.
     */
    private Integer pollenPer(PollenColor color) {
        return config().getPollenPerColor().get(color);
    }

    /**
     * Stacks one {@code flame-heat} on {@code owner} if they are standing in the flame. The
     * monolith's {@code giveHeatEffect}, guard for guard:
     *
     * <pre>{@code
     *   if (!playerLocation.getWorld().equals(flameLocation.getWorld())) return;
     *   if (playerLocation.distanceSquared(flameLocation) > 2) return;
     *   ... new StackableEffectContainer() ... effect.resetTime(); effectService.startEffect(user, effect);
     * }</pre>
     *
     * <p><b>{@code resetTime()} has no counterpart and needs none:</b>
     * {@code BssEffectService.start} begins the clock itself, on a container whose window is still
     * unstarted, and does so before putting it in the map. Calling {@code begin} here as well would
     * be harmless today and wrong the moment the service grew a second path.
     *
     * <p>The world guard compares {@link PlayerPosition#world()} against
     * {@link FieldPosition#world()}, and both are the same {@link
     * dev.matswuuu.simulator.world.SimulatorWorld} id. It used to be a Bukkit world name against
     * an id, so the guard could only ever refuse. See {@link PlayerPosition}.
     */
    private void giveHeat(BeeSwarmPlayer owner, Flame flame) {
        PlayerPosition at = this.positions.positionOf(owner.getId());
        if (at == null || !at.sameWorldAs(flame.position().world())) {
            return;
        }
        if (at.distanceSquaredTo(flame.position()) > HEAT_RADIUS_SQUARED) {
            return;
        }
        this.effectService.start(owner, heatContainer());
    }

    /**
     * The container {@link #giveHeat} starts, built fresh every time.
     *
     * <p>Fresh because the monolith built a fresh one every time too, and because a container
     * carries an id and a window: reusing one would put a second copy of the same object in
     * {@code BssEffectMap}, where it is keyed by that id — so two stacks would collide on one map
     * entry. {@link BssEffectService#start} copies nothing here, which is why the buffs are copied
     * first: {@code statService.enrich} writes {@code displayName} and {@code textureDisplay} on
     * every stat it is handed, and a shared {@code Stat} would be enriched once and then read by
     * every other player's container.
     *
     * <p>The container's map is keyed by {@link Stat#getName()} and by nothing else — the config's
     * {@code buffs} is a LIST of stats rather than a map keyed by name, exactly as
     * {@code modifier.yml} and its siblings write theirs, so there is no second name anywhere that
     * could disagree with the stat's own. A stat with <b>no</b> name is refused loudly instead: the
     * name is what {@code BssEffectMap.activeStats()} → {@code Stat.canMerge} matches on, and a null
     * there would throw out of the next {@code getStatValue} rather than at the point of the mistake.
     */
    BssStackableEffectContainer heatContainer() {
        FlameHeatProperties heat = config().getFlameHeat();
        BssStackableEffectContainer container = new BssStackableEffectContainer();
        container.setEffectId(FlameHeatProperties.EFFECT_ID);
        container.setTexture(heat.getTexture());
        container.setDurationMillis(heat.getDuration().toMillis());
        container.setMaxAmount(heat.getMaxAmount());
        // The monolith's three explicit setters, and all three are the interesting ones:
        // restoringDuration false means a second flame does NOT refresh the running stack,
        // shouldBeSaved false means it dies with the session, and tickable true means the expiry
        // sweep is allowed to end it at all.
        container.setRestoringDuration(false);
        container.setShouldBeSaved(false);
        container.setTickable(true);
        for (Stat buff : heat.getBuffs()) {
            if (buff == null || buff.getName() == null || buff.getName().isBlank()) {
                throw new IllegalStateException("simulator.beeswarm.flame.flame-heat.buffs holds a "
                        + "stat with no name; it cannot be matched to a player's stat and would "
                        + "throw out of the next getStatValue instead of here");
            }
            container.getBuffs().put(buff.getName(), buff.copy());
        }
        return container;
    }

    // ------------------------------------------------------------------ state

    /** How many flames are live. The monolith had no equivalent read; this is for tests and logs. */
    public int activeCount() {
        return this.flames.size();
    }

    /** The live flames, oldest-accessed first. A snapshot; mutating it changes nothing. */
    public Collection<Flame> active() {
        return List.copyOf(this.flames.values());
    }

    /** The live flame on {@code position} for {@code owner}, or empty. */
    public Optional<Flame> at(UUID ownerId, FieldPosition position) {
        return Optional.ofNullable(this.flames.get(keyOf(ownerId, position)));
    }

    /**
     * The config as it is <em>now</em>.
     *
     * <p>{@code ConfigurationService} rebinds a prefix into a fresh instance on every
     * {@code reload()}, so a field holding a {@link FlameConfiguration} would point at the
     * pre-reload bean and a changed lifetime would not take effect until the next boot. Read per
     * call, for {@code BeeTypeAmounts}'s reason.
     */
    private FlameConfiguration config() {
        return this.configuration.get();
    }

    /** The monolith's {@code getKey(Flame)}. See the field's comment. */
    private static String key(Flame flame) {
        return keyOf(flame.playerId(), flame.position());
    }

    private static String keyOf(UUID playerId, FieldPosition position) {
        return playerId + "-" + position.world() + ':' + position.x() + ':' + position.y() + ':'
                + position.z();
    }

    /** The roster entry at {@code beeIndex}, or {@code null}. See {@link #spawnFlame}'s contract. */
    private static BeeSwarmPlayer.BeeEntry entry(BeeSwarmPlayer owner, int beeIndex) {
        List<BeeSwarmPlayer.BeeEntry> bees = owner.getBees();
        if (beeIndex < 0 || beeIndex >= bees.size()) {
            log.warn("Player {} has no bee at index {}, so no flame was spawned for it.", owner.getId(),
                    beeIndex);
            return null;
        }
        return bees.get(beeIndex);
    }

}
