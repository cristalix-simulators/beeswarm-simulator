package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.bee.BeeGatherAmountSource;
import dev.matswuuu.simulator.beeswarm.bee.GatheredBee;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.user.CollectedPollenData;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.utils.CalculationUtil;
import dev.matswuuu.simulator.number.BigNumber;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The server half of gathering: the one that turns a completed bob into banked pollen. Ported from
 * the monolith's {@code dev.matswuuu.beeswarm.bee.handler.ServerBeeGatherHandler}.
 *
 * <p>Everything up to {@link #gather} is {@link BeeGatherHandler} and is already ported — the
 * search, the six-second window, the 36-arrival bob and the per-bee state. This class is the part
 * that could not be: it is the first production caller of
 * {@link PollenManager#collectPollen}, and without it no bee on a live server ever collected
 * anything. The monolith also ran the chain on the client to draw cosmetic bees and left its
 * subclass's {@code gather} empty so the re-simulation would not pay twice; the {@code mod} module
 * has no bee code in this port, so only the server subclass exists and the two are not mirrored.
 *
 * <h2>Read the player twice, on purpose</h2>
 *
 * <p>Two lookups answer two different questions and neither can answer the other's:
 *
 * <ul>
 *   <li><b>{@link #playerLookup}</b> resolves the {@link BeeSwarmPlayer} the monolith's
 *       {@code GamePlayerUtil.getGamePlayer} returned. It is a {@code Function} for the reason
 *       {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler}
 *       documents: {@code SimulatorPlayer.get(UUID)} is a static that goes through {@code Bukkit},
 *       which a unit test cannot call, so the composition root is the only place that knows how a
 *       player is resolved.</li>
 *   <li><b>{@link #player(UUID)}} resolves the Bukkit {@code Player} for its {@link World}.</b>
 *       {@link BeeSwarmPlayer} carries a {@code SimulatorWorld} and no Bukkit one, and
 *       {@link FieldService#getFlowerBlock(Location)} keys its flowers by world <em>name</em>, so
 *       the {@code Location} has to be built over a real world. This is the same seam
 *       {@code ServerBeeEntityController} uses for {@code isPollen}, which reads
 *       {@code player.getWorld()} the same way, and it is overridable for the same reason.</li>
 * </ul>
 *
 * <p>A player who left between the tick that chose the target and the tick that delivered it
 * resolves to {@code null} in both, and the delivery is dropped. That is a normal race — the quit is
 * a Bukkit event and the chain may run once more before it is processed — so it is returned from
 * quietly, the same way {@code makeHoney} treats the same race and the same way the monolith's
 * {@code GamePlayerUtil} returning nothing would have been.
 *
 * <h2>No chunk is touched here, and that is not an oversight</h2>
 *
 * <p>{@link FieldService#getFlowerBlock(Location)} is a map lookup on
 * {@code (world name, block x, block y, block z)} — it reads no block and needs no loaded chunk. The
 * one call on this path that does touch the world is {@code BeeEntityController.isPollen}, during
 * the search, and that is where {@link dev.matswuuu.simulator.beeswarm.field.PollenBlocks}'s
 * unloaded-chunk guard lives. A {@code V3} cannot be looked up directly, hence the {@code Location},
 * and that is the whole reason one is built: it carries the world, not because a block is read.
 *
 * <h2>The perk multiplier is a per-player question, and the {@code 1} branch is still there</h2>
 *
 * <p>The monolith multiplied by {@code 4D} when the player held {@code Perk.DOUBLE_POLLEN} and by
 * {@code 1D} otherwise. For two waves this was a constant {@code 1D} with a comment saying perks
 * were Wave 2 and nothing could hold the string {@code "double_pollen"}; Wave 2's perk slice gave
 * {@code configs/perk.yml} the name and this class the lookup, so {@link #pollenPerkMultiplier}
 * asks per player and the constant is the {@code 4} again.
 *
 * <p>Two things were kept from that placeholder, and both are deliberate. The no-perk branch is the
 * literal {@code 1} rather than a skipped multiplication, because multiplying by it is exact rather
 * than approximate — a trip pays precisely what the bee's amount and stats say, which is what the
 * monolith paid a player with no perk. And the multiplication stays <b>in the chain</b> rather than
 * being deleted, so the perk is visible in the arithmetic instead of absent from it. Do not
 * "simplify" {@link #tripValue} by dropping {@link CalculationUtil#applyMultipliers}.
 *
 * <p>It is a {@code BssPerk} constant and not a {@code Stat}, and that is not a shortcut: the
 * platform's {@code PerkDefinition} has four fields and no stat, so a perk cannot grant one even in
 * principle. The multiplier is chosen in Java at the call site, exactly as the monolith chose it.
 *
 * <h2>What is not here</h2>
 *
 * <ul>
 *   <li><b>{@code BeeGatherEvent} as an event.</b> There is no application event bus on this
 *       platform, and this repository's standing answer is to flatten an event into a direct call
 *       with a typed payload rather than to reintroduce a smaller one in its place. The reserved
 *       line fired on the monolith's exact condition; the flame and bubble slice of Wave 3 supplied
 *       the listeners, so it is now that line — see {@link #onGathered}.</li>
 *   <li><b>{@code PlayerCollectPollenEvent} and the quest and leaderboard writes.</b> Neither the
 *       event nor any listener exists, and {@link PollenManager} already records the same omission
 *       for its own callers — see its class comment, "What is not here". Nothing is duplicated
 *       here.</li>
 * </ul>
 *
 * <h2>Threading: main thread</h2>
 *
 * <p>{@link #player(UUID)} is Bukkit and {@link FieldService#getFlowerBlock(Location)} is not, but
 * {@link PollenManager#collectPollen} writes the player's pollen and the flower's value, so this is
 * main-thread only. That is where it is: {@link BeeGatherHandler#handle} runs from the tick loop,
 * and it must never be reached from the injected {@code executor}.
 *
 * <h2>DOC DRIFT (fix when the package settles)</h2>
 *
 * <p>This class lives in {@code bee.handler}, which is where the monolith's did. Its sibling
 * {@code ServerBeeHiveHandler} is in {@code bee.controller.handler}, beside the abstract
 * {@link BeeGatherHandler} it extends — so the two concrete handlers are in different packages.
 * Both answers are defensible and only one of them is right; the composition root and the tests
 * import this one from here, and moving it is a package rename with no behavioural change.
 */
public class ServerBeeGatherHandler extends BeeGatherHandler {

    /**
     * The {@code Perk.DOUBLE_POLLEN} multiplier, which is {@code 4} in the monolith.
     *
     * <p>It was a constant of {@code 1} for two waves because nothing could hold the string
     * {@code "double_pollen"}; it is now {@link dev.matswuuu.simulator.beeswarm.perk.BssPerk}'s and
     * is asked per player, because the perk exists. The no-perk branch is still the literal
     * {@code 1} the monolith wrote, and it is applied as a multiplier rather than skipped so the
     * perk stays visible in the arithmetic.
     *
     * @see #pollenPerkMultiplier(BeeSwarmPlayer)
     */
    public static final double POLLEN_PERK_MULTIPLIER = BssPerk.DOUBLE_POLLEN_MULTIPLIER;

    private final FieldService fieldService;
    private final PollenManager pollenManager;
    private final BeeGatherAmountSource gatherAmount;

    /**
     * How a player id becomes the {@link BeeSwarmPlayer}. See "Read the player twice, on purpose".
     */
    private final Function<UUID, BeeSwarmPlayer> playerLookup;

    /**
     * The monolith's {@code new BeeGatherEvent(user, bee, flowerBlock).callEvent()}, flattened.
     *
     * <p>A {@link Consumer} and not a listener registry, deliberately. Every other event this
     * repository has flattened — {@code UserCollectTokenEvent}, {@code
     * GamePlayerPlaceSprinklerEvent}, {@code UserPressStructureEvent} — became a direct call, and
     * the composition root composes the two listeners into one lambda rather than handing the
     * handler a {@code List}. A registry here would be the second invisible place behaviour could
     * appear from, which is what {@link GatheredBee}'s class comment argues against.
     *
     * <p>{@link GatheredBee} carries the <em>index</em> and not the resolved bee: the monolith read
     * {@code user.getBees().get(beeIndex)} inside the tick, and a roster can shrink between the tick
     * that chose a bee and the tick that delivered it.
     */
    private final Consumer<GatheredBee> onGathered;

    public ServerBeeGatherHandler(BeeEntityController beeEntityController,
                                  FieldService fieldService,
                                  PollenManager pollenManager,
                                  BeeGatherAmountSource gatherAmount,
                                  Function<UUID, BeeSwarmPlayer> playerLookup,
                                  Consumer<GatheredBee> onGathered) {
        super(beeEntityController);
        this.fieldService = Objects.requireNonNull(fieldService, "fieldService");
        this.pollenManager = Objects.requireNonNull(pollenManager, "pollenManager");
        this.gatherAmount = Objects.requireNonNull(gatherAmount, "gatherAmount");
        this.playerLookup = Objects.requireNonNull(playerLookup, "playerLookup");
        this.onGathered = Objects.requireNonNull(onGathered, "onGathered");
    }

    /**
     * The perk half of {@link #POLLEN_PERK_MULTIPLIER}, for one player: the monolith's
     * {@code gamePlayer.getSubscriptions().containsKey(Perk.DOUBLE_POLLEN) ? 4D : 1D}, verbatim.
     *
     * @throws NullPointerException if the player is {@code null}, which cannot happen on the
     *                              {@link #gather} path — it returns before pricing a trip with no
     *                              owner — and would be a wiring bug rather than a race
     */
    public static double pollenPerkMultiplier(BeeSwarmPlayer owner) {
        return BssPerk.doublePollenMultiplier(owner);
    }

    /**
     * The Bukkit player for this id, or {@code null}.
     *
     * <p>Overridable so a unit test can drive the world hook without a live server — the same reason
     * {@code ServerBeeEntityController.player(UUID)} and {@code BeeGatherHandler.now()} are
     * overridable. Production never overrides it.
     */
    protected Player player(UUID playerId) {
        return Bukkit.getPlayer(playerId);
    }

    /**
     * One completed bob: the block the search chose is resolved back to a
     * {@link FlowerBlock}, the trip is priced, and the pollen is banked.
     *
     * <p>A block that resolves to no flower is dropped, exactly as the monolith's
     * {@code if (flowerBlock == null) return}. It is reachable: the search only offers a block
     * {@code isPollen} accepted, and the field that covers the block lives in a configured world,
     * so a field declared in a different world from the player's is a cell the search can pick and
     * the lookup cannot resolve.
     */
    @Override
    public void gather(UUID playerId, int beeIndex, V3 block) {
        BeeSwarmPlayer owner = this.playerLookup.apply(playerId);
        Player bukkitPlayer = player(playerId);
        if (owner == null || bukkitPlayer == null) {
            return;
        }

        Location location = new Location(bukkitPlayer.getWorld(),
                block.getX(), block.getY(), block.getZ());
        FlowerBlock flowerBlock = this.fieldService.getFlowerBlock(location);
        if (flowerBlock == null) {
            return;
        }

        // PollenSource.BEE on purpose: PollenManager exempts the bee from the barren-block refusal,
        // so "this trip came back with nothing" is an outcome and not a reason to abandon the
        // animation. See PollenManager's class comment.
        CollectedPollenData collected = this.pollenManager.collectPollen(owner, flowerBlock,
                PollenSource.BEE, tripValue(owner, beeIndex));

        // The trigger condition the monolith's fire used, preserved and now a real line. It read
        // `if (pollenData.source() != null)`, and CollectedPollenData carries a null source for
        // EVERY rejection — so a refused collection fires nothing. That is the monolith's rule
        // and not an obvious one: a player at capacity, or on a field their bee count does not
        // open, does not fill it with flames.
        if (collected.source() != null) {
            this.onGathered.accept(new GatheredBee(owner, beeIndex, flowerBlock));
        }
    }

    /**
     * What one trip is worth: the bee's own amount, scaled by {@link BeeStatNames#BEE_POLLEN} and
     * then by {@link #pollenPerkMultiplier(BeeSwarmPlayer)}, floored at zero.
     *
     * <p>The floor is the monolith's, not this platform's: its {@code CalculationUtil.calculate}
     * ended with {@code Math.max(0, value)}, and a negative {@code BEE_POLLEN} reaches it.
     * {@link dev.matswuuu.simulator.beeswarm.hive.PollenConversionService} does its own flooring
     * for the same reason on the hive side.
     *
     * <p>{@code BEE_POLLEN} is the first reader of that stat in this repository. It is declared in
     * {@code stat.yml} as {@code type: flat} at {@code defaultValue: 1.0} and is in
     * {@link BeeStatNames#allRequired()}, so {@code StatRegistry} turns a missing declaration into a
     * startup failure and a booted server always has it.
     */
    private double tripValue(BeeSwarmPlayer owner, int beeIndex) {
        BigNumber value = owner.calculate(
                new BigNumber(this.gatherAmount.gatherAmount(owner, beeIndex)),
                BeeStatNames.BEE_POLLEN);
        value = CalculationUtil.applyMultipliers(value, List.of(pollenPerkMultiplier(owner)));
        return Math.max(0D, value.toDouble());
    }

}
