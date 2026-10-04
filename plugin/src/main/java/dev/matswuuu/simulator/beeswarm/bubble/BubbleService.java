package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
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
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.LongSupplier;

/**
 * Spawning bubbles, and the sweep that pops them. The monolith's
 * {@code dev.matswuuu.beeswarm.bubble.BubbleService}, whole: registry, spawn, the
 * {@code @Scheduled(fixedRate = 500, MILLISECONDS) tick} and its {@code popBubble}.
 *
 * <h2>A bubble is a one-shot, and the order in the sweep is what makes it one</h2>
 *
 * <p>Per bubble: a logged-out owner drops it; an <b>already-expired</b> bubble is dropped
 * <em>without</em> popping; otherwise the pop runs — same world or drop, more than two blocks
 * squared away or keep, in range and it pays and pops. So unlike a flame, which pays on the pass
 * that retires it, <b>a bubble that outlives its window pays nothing at all</b>. That is the
 * monolith's {@code currentTime > bubble.removeTime() || popBubble(...)}, short-circuit order, and
 * it is preserved exactly.
 *
 * <p>A flame sweeps once a second ({@code FlameService.PERIOD_TICKS}, twenty ticks); a bubble
 * twice a second, because the monolith's was {@code fixedRate = 500, TimeUnit.MILLISECONDS} — the
 * same four-second lifetime, twice the resolution on whether someone is standing in it.
 *
 * <h2>The registry is a set, not a keyed cache, and that is a real difference</h2>
 *
 * <p>The monolith's flame registry was a {@code Cache} keyed by owner-and-block, so a second flame on
 * the same flower <em>replaced</em> the first. Its bubble registry was
 * {@code Set<Bubble>.add} — {@code Bubble} is a record, so two bubbles for the same owner and block
 * are <b>equal</b> and the second is dropped, but a bubble with a different multiplier (a different
 * bee, or a different level) is a second entry and both are live. Reproduced as a
 * {@link Set} rather than "improved" into a map: the flame's replacement behaviour and the bubble's
 * stacking behaviour are two different rules and neither is a bug to be tidied.
 *
 * <h2>Two extra inputs the flame did not need</h2>
 *
 * <ul>
 *   <li><b>{@link WorldFlowers}.</b> The pop asks the world whether a block is still a flower, which
 *       is a {@code Block} read and needs a Bukkit {@code World}; see that interface.</li>
 *   <li><b>{@link PlayerPositions}.</b> The pop measures the owner against the bubble's block, and
 *       {@code SimulatorPlayer.getPlayer()} goes through {@code Bukkit}. Same seam, same reason, as
 *       the flame's.</li>
 * </ul>
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code SpawnBubblesPayload} and its {@code sendData}.</b> The payload carried the
 *       positions and removal times of the bubbles just spawned; its only reader is
 *       {@code beeswarm-mod-mob}'s {@code SpawnBubblesPayloadListener}, and the bubble's own
 *       rendering was a client {@code GeodesicDome} mesh built in
 *       {@code beeswarm-mod-mob/.../bubble/GeodesicDome.java} from no asset this repository ships.
 *       The platform has {@code WorldDisplay}/{@code ModelDisplay} and {@code TextureDisplay}, and a
 *       bubble could in principle be a viewer-scoped world object — but there is nothing to point a
 *       {@code ModelDisplay} at, no client listening on {@code sim:add-vis-objects}, and this
 *       repository's {@code mod} is a twelve-line entrypoint. <b>The payload is inert and nothing
 *       replaces it.</b> {@code BssChannel.BUBBLE_SPAWN} already exists and is not sent.</li>
 *   <li><b>{@code PlayerCollectPollenGatheringBubbleEventListener} is ported.</b> The player's
 *       {@code GATHERING_BUBBLE} passive needs six of seven modifier slots on one equipped item,
 *       and its producer was {@code PlayerCollectPollenEvent} — fired from inside the then-frozen
 *       {@link PollenManager#collectPollen}. That class now fires the notification as a flattened
 *       consumer at the monolith's exact line, and
 *       {@link dev.matswuuu.simulator.beeswarm.bubble.BubbleCollectPollenListener} is composed into
 *       it by the composition root. <b>No new service method came with it</b>: the monolith's
 *       pollen path picked a random bee and called the same {@code spawnBubble(User, Bee, Location)}
 *       the bee path calls, so it is an index and not a new overload. What the refusal cost and what
 *       it now has back is named in the report for that slice.</li>
 *   <li><b>{@code ToolDigBubbleEventListener}.</b> The bubble-wand's dig pattern — a radius-3 disc
 *       carved out of a field by the player. Its event is {@code ToolDigEvent} from {@code item/},
 *       which is frozen and has no ported class, and the {@code bubble-wand} item it reads the
 *       pattern off is registered but has no use handler that digs. See the report.</li>
 *   <li><b>{@code spawnProbabilityMultiplier}'s writer.</b> Carried at {@code 1} and written by
 *       the rain handler that has since been removed. Same argument as
 *       {@code FlameService.setLifetimeMultiplier}.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #tick()} writes {@code FlowerBlock.value} through {@link PollenManager} and reads the
 * world through {@link WorldFlowers}, and it is a Bukkit repeating task scheduled through
 * {@link SafeScheduler} in {@code BeeSwarmSimulatorModule.postInit()} at {@link #PERIOD_TICKS}. Never
 * from the injected {@code executor}.
 */
@Slf4j
public class BubbleService {

    /** {@link SafeScheduler}'s task name. */
    public static final String TASK_NAME = "beeswarm-bubble-sweep";

    /**
     * Ten ticks — half a second, and the monolith's
     * {@code @Scheduled(fixedRate = 500, timeUnit = TimeUnit.MILLISECONDS)} verbatim.
     *
     * <p>Half of {@link dev.matswuuu.simulator.beeswarm.flame.FlameService#PERIOD_TICKS}, so a
     * bubble that expires is noticed within half a second of its {@code removeTime} where a flame is
     * noticed within a second. Both are the monolith's periods, not a choice made here.
     */
    public static final long PERIOD_TICKS = 10L;

    /**
     * The monolith's {@code playerLocation.distanceSquared(bubbleLocation) > 2}, verbatim — the same
     * literal as {@link dev.matswuuu.simulator.beeswarm.flame.FlameService#HEAT_RADIUS_SQUARED} and
     * for the same reason: both were written the same way, so a player standing in a bubble is
     * standing in a flame.
     */
    public static final double POP_RADIUS_SQUARED = 2.0D;

    private final FieldService fieldService;
    private final PollenManager pollenManager;
    private final ConfigSupplier<BubbleConfiguration> configuration;
    private final WorldFlowers worldFlowers;
    private final Function<UUID, BeeSwarmPlayer> playerLookup;
    private final PlayerPositions positions;
    private final LongSupplier clock;

    /**
     * The monolith's {@code Set<Bubble> bubbles = ConcurrentHashMap.newKeySet()}.
     *
     * <p>A concurrent set because the sweep removes while iterating: {@code removeIf} on a
     * {@code ConcurrentHashMap.keySet()} is the one removal that is safe to run against the live
     * view. {@link #tick()} takes a snapshot instead and removes from the set, which is the same
     * guarantee without the concurrent collection — but the set type is kept, because a plain
     * {@code HashSet} would throw {@code ConcurrentModificationException} the moment a caller
     * iterated {@link #active()} while a sweep was mid-pass, and this project prefers the honest
     * container to a documented hazard.
     */
    private final Set<Bubble> bubbles = ConcurrentHashMap.newKeySet();

    /**
     * The monolith's {@code spawnProbabilityMultiplier}, defaulted to {@code 1} and <b>written by
     * nothing here</b>.
     *
     * <p><b>It now has no writer at all, and that is the removal's whole effect here.</b> Its one
     * writer was {@code RainPhenomenonHandler}, reading
     * {@code beeswarm.phenomenon.rain.bubble-spawn-probability-multiplier}, and that handler was the
     * ONLY thing in this repository that ever wrote it. The phenomenon system has since been removed
     * outright, so the field is back to being written by nothing outside {@code BubbleServiceTest}
     * — which is exactly the state the bubble slice shipped in, and the state
     * {@link #setSpawnProbabilityMultiplier(double)} and its own test still hold. The paired field on
     * the flame side is {@code FlameService.setLifetimeMultiplier}, which lost its writer the same
     * way.
     */
    private double spawnProbabilityMultiplier = 1.0D;

    public BubbleService(FieldService fieldService,
                         PollenManager pollenManager,
                         ConfigSupplier<BubbleConfiguration> configuration,
                         WorldFlowers worldFlowers,
                         Function<UUID, BeeSwarmPlayer> playerLookup,
                         PlayerPositions positions,
                         LongSupplier clock) {
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.pollenManager = Objects.requireNonNull(pollenManager, "pollenManager");
        this.configuration = Objects.requireNonNull(configuration, "configuration");
        this.worldFlowers = Objects.requireNonNull(worldFlowers, "worldFlowers");
        this.playerLookup = Objects.requireNonNull(playerLookup, "playerLookup");
        this.positions = Objects.requireNonNull(positions, "positions");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * The monolith's {@code setSpawnProbabilityMultiplier}, and the line a rain handler writes.
     *
     * @see #spawnProbabilityMultiplier
     */
    public void setSpawnProbabilityMultiplier(double spawnProbabilityMultiplier) {
        this.spawnProbabilityMultiplier = spawnProbabilityMultiplier;
    }

    /** The multiplier a rain would be writing. Exposed so a test can assert it reached a roll. */
    public double getSpawnProbabilityMultiplier() {
        return this.spawnProbabilityMultiplier;
    }

    /**
     * The chance an eligible bee gathering spawns a bubble: the monolith's
     * {@code bubbleConfiguration.getGatherSpawnProbability() * spawnProbabilityMultiplier}, verbatim.
     *
     * <p>Multiplied here rather than in the listener, which is where the monolith multiplied it, and
     * read bare. The multiplier is {@code 1} for the whole life of the server now that the rain
     * handler that used to raise it is gone, so this reads as the bare config value — but it is
     * still the product rather than the value, because the field is this service's API and
     * {@code BubbleServiceTest} drives both halves of it.
     */
    public double getGatherSpawnProbability() {
        return config().getGatherSpawnProbability() * this.spawnProbabilityMultiplier;
    }

    // ------------------------------------------------------------------ spawning

    /**
     * Spawns a bubble at {@code position} for {@code owner}.
     *
     * <p>The monolith's {@code spawnBubble(User gamePlayer, Bee bee, Location location)}. Its
     * multiplier is {@code beeLevel × beeLevelMultiplier}, plus
     * {@link BubbleConfiguration#getGiftedBlueBeeMultiplier()} when the bee is gifted — the gift term
     * a flame's bee path does not have, and the reason {@code BubbleConfiguration} carries it.
     *
     * <p><b>The gift term is inert today</b> and that is {@code ServerBee#isGifted()}'s documented
     * gap, not a decision: {@code BeeEntry} is a frozen document element with no {@code gifted}
     * field, so no bee on this platform can be gifted and no income is lost. The arithmetic is
     * complete so that the gifting wave changes nothing here.
     *
     * @param beeIndex the gathering bee's index in {@link BeeSwarmPlayer#getBees()}
     * @return the bubble now in the registry, or {@code null} when {@code beeIndex} names no bee —
     *         the monolith's {@code IndexOutOfBoundsException} turned into an answer, for
     *         {@code FlameService#spawnFlame}'s reason
     */
    public Bubble spawnBubble(BeeSwarmPlayer owner, int beeIndex, FieldPosition position) {
        BeeSwarmPlayer.BeeEntry bee = entry(owner, beeIndex);
        if (bee == null) {
            return null;
        }
        ServerBee serverBee = new ServerBee(bee);
        BubbleConfiguration config = config();
        double multiplier = serverBee.getLevel() * config.getBeeLevelMultiplier();
        if (serverBee.isGifted()) {
            multiplier += config.getGiftedBlueBeeMultiplier();
        }
        Bubble bubble = new Bubble(owner.getId(), position, multiplier,
                this.clock.getAsLong() + config.getLifetime().toMillis());
        this.bubbles.add(bubble);
        return bubble;
    }

    // ------------------------------------------------------------------ the sweep

    /**
     * One bubble sweep: the monolith's {@code @Scheduled} tick, body for body.
     *
     * @return how many flowers were collected from, which is what {@code BubbleServiceTest} asserts
     *         and what makes the mutation guards non-vacuous. <b>Not</b> the number of bubbles
     *         popped: that is {@link #activeCount()} before and after.
     */
    public int tick() {
        long now = this.clock.getAsLong();
        int collected = 0;
        for (Bubble bubble : new ArrayList<>(this.bubbles)) {
            BeeSwarmPlayer owner = this.playerLookup.apply(bubble.playerId());
            if (owner == null) {
                // GamePlayerUtil.getGamePlayer returning nothing. Drop it and pay nothing.
                this.bubbles.remove(bubble);
                continue;
            }
            // Expiry is tested BEFORE the pop, so an expired bubble pays nothing. The monolith's
            // `currentTime > removeTime() || popBubble(...)` short-circuits in exactly this order.
            if (now > bubble.removeTime()) {
                this.bubbles.remove(bubble);
                continue;
            }
            // The pop's three guards, in the monolith's order, and the two "drop" answers are NOT
            // the same answer. `popBubble` returned true for an absent player and true for another
            // world - both DROP the bubble - and false only for "too far away", which KEEPS it:
            //
            //     if (!playerLocation.getWorld().equals(bubbleLocation.getWorld())) return true;
            //     if (playerLocation.distanceSquared(bubbleLocation) > 2) return false;
            //     ... collect over the disc ...
            //     return true;
            //
            // So a bubble left behind in another world is GONE on the next sweep, silently and
            // unpaid, rather than waiting for its owner to walk back to it. That is the monolith's
            // behaviour and it is kept: a bubble in a world its owner is not in is unreachable by
            // definition, so keeping it alive would only spend registry capacity until its window
            // closed anyway.
            //
            // It is spelled out here rather than folded into a predicate because collapsing the two
            // DROPs and the one KEEP into a boolean is exactly the mistake that turns a DROP into a
            // WAIT, and BubbleServiceTest holds the difference down from both sides.
            //
            // The world comparison is by SimulatorWorld id, the same identity the
            // FieldPosition on the other side carries. It used to be a Bukkit world name against
            // an id, which meant this guard could only ever refuse; see
            // dev.matswuuu.simulator.beeswarm.util.PlayerPosition.
            PlayerPosition at = this.positions.positionOf(bubble.playerId());
            if (at == null || !at.sameWorldAs(bubble.position().world())) {
                this.bubbles.remove(bubble);
                continue;
            }
            if (at.distanceSquaredTo(bubble.position()) > POP_RADIUS_SQUARED) {
                continue;
            }
            collected += collectOverDisc(owner, bubble);
            this.bubbles.remove(bubble);
        }
        return collected;
    }

    /**
     * The monolith's pop loop, both halves of its condition kept:
     *
     * <pre>{@code
     *   var blocks = PatchUtil.getSurroundingPatches(patchesCollect, bubbleLocation.getBlock());
     *   for (var block : blocks) {
     *       var flowerBlock = fieldService.getFlowerBlock(block);
     *       if (flowerBlock == null || !fieldService.isFlower(block)) continue;
     *       ... collectPollen(user, flowerBlock, PASSIVE_ABILITY, calculation with INSTANT_BUBBLE_CONVERSION) ...
     *   }
     * }</pre>
     *
     * <p><b>The {@code !isFlower(block)} half is not dropped</b>, and it is the reason this class
     * takes a {@link WorldFlowers}: without it a bubble would pay out of a block the world no longer
     * holds a flower in, which is reachable because {@code FieldService}'s map is built at boot and
     * never reconciled with the world afterwards.
     *
     * @return how many flowers were attempted, which {@link #tick()} adds to its own count
     */
    private int collectOverDisc(BeeSwarmPlayer owner, Bubble bubble) {
        BubbleConfiguration config = config();
        FieldPosition centre = bubble.position();
        int attempted = 0;
        for (FieldPosition position : PatchUtil.surroundingPatches(config.getPatchesCollect(), centre)) {
            FlowerBlock flower = this.fieldService.getFlowerBlock(position);
            if (flower == null || !this.worldFlowers.isFlower(position.world(), position.x(),
                    position.y(), position.z())) {
                continue;
            }
            if (!flower.hasFlower()) {
                continue;
            }
            Integer pollenPerColor = pollenPer(flower.getColor());
            if (pollenPerColor == null) {
                continue;
            }
            PollenCalculation calculation = new PollenCalculation()
                    .withFunction(_ -> tripValue(owner, bubble, pollenPerColor))
                    .withInstantStats(BeeStatNames.instantConversion(PollenColor.BUBBLE));
            this.pollenManager.collectPollen(owner, flower, PollenSource.PASSIVE_ABILITY, calculation);
            attempted++;
        }
        return attempted;
    }

    /**
     * What one pop is worth: {@code pollenPerColor × BUBBLE_POLLEN × multiplier × doublePollenPerk},
     * floored at zero.
     *
     * <p>Identical in shape to {@code FlameService.tripValue}, down to the floor and to the perk's
     * literal {@code 1} branch staying in the chain. The two are separate methods rather than one
     * shared helper because they are two numbers with two names, and the one thing that differs
     * between them — the stat they multiply by — is the whole reason the two subsystems exist.
     */
    private double tripValue(BeeSwarmPlayer owner, Bubble bubble, int pollenPerColor) {
        BigNumber value = owner.calculate(new BigNumber(pollenPerColor),
                BeeStatNames.pollen(PollenColor.BUBBLE));
        value = CalculationUtil.applyMultipliers(value,
                List.of(bubble.multiplier(), BssPerk.doublePollenMultiplier(owner)));
        return Math.max(0D, value.toDouble());
    }

    /**
     * What the config says a flower of this colour is worth here, or {@code null} when it says
     * nothing.
     *
     * <p>{@code null} is a refusal, not a zero, for {@code FlameService#pollenPer}'s reason: the
     * monolith would have thrown a {@code NullPointerException} out of a {@code @Scheduled} method.
     * Unreachable with the shipped files: {@code field.yml} grows {@code WHITE}, {@code RED} and
     * {@code BLUE} only and both shipped maps declare all three.
     */
    private Integer pollenPer(PollenColor color) {
        return config().getPollenPerColor().get(color);
    }

    // ------------------------------------------------------------------ state

    /** How many bubbles are live. */
    public int activeCount() {
        return this.bubbles.size();
    }

    /** The live bubbles. A snapshot; mutating it changes nothing. */
    public Collection<Bubble> active() {
        return List.copyOf(this.bubbles);
    }

    /** The live bubbles {@code ownerId} owns. */
    public Collection<Bubble> ownedBy(UUID ownerId) {
        return this.bubbles.stream().filter(bubble -> bubble.playerId().equals(ownerId)).toList();
    }

    /** Whether {@code bubble} is still live. For a test asserting a pop rather than a count. */
    public boolean isActive(Bubble bubble) {
        return this.bubbles.contains(bubble);
    }

    /** The first live bubble {@code ownerId} owns, or empty. */
    public Optional<Bubble> anyOf(UUID ownerId) {
        return ownedBy(ownerId).stream().findFirst();
    }

    /**
     * The config as it is <em>now</em>, for {@code BeeTypeAmounts}' reason: a captured bean would
     * freeze every balance number at boot and a {@code /sim reload} would not take effect.
     */
    private BubbleConfiguration config() {
        return this.configuration.get();
    }

    /** The roster entry at {@code beeIndex}, or {@code null}. See {@link #spawnBubble}'s contract. */
    private static BeeSwarmPlayer.BeeEntry entry(BeeSwarmPlayer owner, int beeIndex) {
        List<BeeSwarmPlayer.BeeEntry> bees = owner.getBees();
        if (beeIndex < 0 || beeIndex >= bees.size()) {
            log.warn("Player {} has no bee at index {}, so no bubble was spawned for it.",
                    owner.getId(), beeIndex);
            return null;
        }
        return bees.get(beeIndex);
    }

}
