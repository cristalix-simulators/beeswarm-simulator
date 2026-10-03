package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bee.BeeGatherAmountSource;
import dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.perk.BssPerk;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The gather delivery: the first place a bee's flight turns into banked pollen.
 *
 * <p>Everything here is production code except where a name says otherwise. A real
 * {@link ServerBeeGatherHandler}, a real {@link FieldService} over a real field, a real
 * {@link PollenManager}, a real {@link BeeSwarmPlayer} with real {@link FlatStat}/{@link PercentStat}
 * registrations on the platform's own stat cache, and the real {@link BeeGatherHandler} search and
 * 36-arrival bob above it.
 *
 * <p><b>The one substituted input is the gather amount.</b> It came from {@code beeType.yml}, which
 * this slice ported, so {@link FixedGatherAmount} is no longer standing in for anything: it is a
 * fixture that lets every other test in this class state its expected pollen as {@code TRIP} rather
 * than as a product of a config lookup and a level. The shipped {@link BeeTypeAmounts} is exercised
 * in its own right by {@link #theShippedSourceAnswersTheMonolithsNumberForTheBeesType()} and
 * {@link #aBeeWhoseTypeTheCatalogueLostFailsTheDeliveryLoudlyRatherThanPayingNothing()}, and the
 * argument for refusing rather than answering zero is still checked against the real handler by
 * {@link #aZeroGatherAmountWouldBobAndDeliverNothingForever()}.
 *
 * <h2>The bob is {@code BeeGatherHandlerTest}'s; this class only needs it to finish</h2>
 *
 * <p>Every test drives the parent's {@code handle} until the delivery lands, so the arrival count is
 * a fixture rather than a claim. What is asserted here is the delivery and the pricing, which is the
 * part this handler adds.
 */
class ServerBeeGatherHandlerTest {

    private static final UUID PLAYER_ID = new UUID(7, 7);
    private static final String WORLD = "gather-test-world";
    private static final String FIELD = "gather-field";

    /**
     * The middle of the test field, which is the block the gather search reaches.
     *
     * <p>Not an arbitrary coordinate: {@code BeeEntityController.getArea(7)} sorts x-then-z, so cell
     * zero is {@code (-7, 0, -7)}, and with the clock pinned and the player at {@code (0, 64, 0)}
     * {@link BeeGatherHandler} adds that to the player's position at the player's own height. Putting
     * the field's middle there is what lets a real {@link FieldService} resolve the searched block
     * through {@code getFlowerBlock(Location)} instead of a stubbed boolean.
     */
    private static final V3 FIELD_MID = new V3(-7, 64, -7);

    /** What one trip is worth: a fixture, standing in for nothing since the catalogue was ported. */
    private static final double TRIP = 10.0;

    /**
     * The bond that buys {@link BeeUtil#MAX_LEVEL}, read off the curve rather than copied out of it.
     *
     * <p>It is {@link Long#MAX_VALUE}, because {@code 10 * 2.7^42} is about 1.3e19 and
     * {@code Math.round} saturates rather than wrapping — {@code BeeUtil}'s class comment makes that
     * the reason the last key is a real maximum. Using the key rather than the literal means a curve
     * change moves this test's expectation with it.
     */
    private static final long BOND_AT_MAX_LEVEL = BeeUtil.BOND_PER_LEVEL.lastKey();

    /** Enormous, because the shipped {@code CAPACITY} is {@code 0.0} and would refuse everything. */
    private static final double CAPACITY = 1e9;

    /** {@code stat.yml} reads {@code BEE_POLLEN}, {@code POLLEN}, {@code WHITE_POLLEN},
     *  {@code CAPACITY} and {@code GOO} as {@code type: flat}. */
    private static final List<String> FLAT_NAMES = List.of(
            BeeStatNames.BEE_POLLEN,
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.CAPACITY,
            BeeStatNames.GOO,
            BeeStatNames.HONEY_PER_POLLEN);

    /** The names it declares {@code type: percent}. Every one is read bare; see {@link BeeStatNames}. */
    private static final List<String> PERCENT_NAMES = List.of(
            BeeStatNames.INSTANT_CONVERSION,
            BeeStatNames.instantConversion(PollenColor.WHITE),
            BeeStatNames.GOO_CONVERSION,
            BeeStatNames.CRITICAL_CHANCE,
            BeeStatNames.CRITICAL_POWER,
            BeeStatNames.SUPER_CRITICAL_CHANCE,
            BeeStatNames.SUPER_CRITICAL_POWER);

    private TestBees.StubController controller;
    private FieldService fields;
    private PollenManager funnel;
    private Player bukkitPlayer;
    private BeeSwarmPlayer owner;

    @BeforeEach
    void setUp() {
        // The search picks its cell out of a global three-second bucket, so the clock is pinned for
        // the same reason BeeGatherHandlerTest pins it.
        TestBees.pinClock();

        this.controller = new TestBees.StubController();
        this.controller.playerPosition = new V3(0, 64, 0);
        this.controller.pollen = true;

        this.fields = new FieldService(TestWorldIds.NAMED, List.of(new Field(
                FIELD, 1, 0, FieldColor.WHITE, Map.of(PollenColor.WHITE, 100.0),
                new FieldArea(WORLD, FIELD_MID, 1, 0))));
        this.funnel = new PollenManager(this.fields, new FixedRoll(), TestBridges.recording());

        World world = mock(World.class);
        when(world.getName()).thenReturn(WORLD);
        this.bukkitPlayer = mock(Player.class);
        when(this.bukkitPlayer.getWorld()).thenReturn(world);

        this.owner = player(Map.of());
    }

    @AfterEach
    void tearDown() {
        TestBees.releaseClock();
    }

    // ---------------------------------------------------------------- the delivery

    /**
     * The whole point: a completed bob reaches {@link PollenManager#collectPollen} and the pollen
     * lands in the bank.
     *
     * <p>Before the handler existed this was unreachable in {@code src/main}. Every other test in
     * this class depends on it, so it is also the test that fails first if the delivery path breaks.
     */
    @Test
    void aCompletedBobBanksTheBeesOwnAmountThroughTheRealFunnel() {
        TestBees.StubBee bee = flyToTarget();

        assertEquals(TRIP, this.owner.getPollen(), 1e-9,
                "one trip of " + TRIP + " and nothing else in the chain touches the bank");

        // And the delivery really came off the bob rather than off the fixture: the handler spent
        // its per-bee state on it, so the next call re-searches instead of collecting twice.
        this.controller.move(PLAYER_ID, 0, bee, 1.0F);
        assertEquals(TRIP, this.owner.getPollen(), 1e-9,
                "a fresh search has not reached 36 arrivals, so the bank must not move again");
    }

    /**
     * {@code BEE_POLLEN} scales the trip, and this handler is the stat's only reader in the tree.
     *
     * <p>It is declared in {@code stat.yml} as {@code type: flat} at {@code defaultValue: 1.0} and is
     * in {@link BeeStatNames#allRequired()}, so a booted server always has it. This is the assertion
     * that the wiring reaches that read at all.
     */
    @Test
    void theTripIsScaledByTheBeePollenStat() {
        this.owner = player(Map.of(BeeStatNames.BEE_POLLEN, 3.0));

        flyToTarget();

        assertEquals(3.0 * TRIP, this.owner.getPollen(), 1e-9,
                "the monolith multiplied the gather amount by BEE_POLLEN before anything else");
    }

    /**
     * The monolith's {@code Math.max(0, value)}, kept.
     *
     * <p>{@code CalculationUtil.calculate} ended with a floor, and a negative {@code BEE_POLLEN}
     * reaches it — {@code stat.yml} gives the stat a {@code minValue: 0.0}, but a grant can put it
     * anywhere, and crediting a negative trip would take pollen out of a player for flying a bee.
     */
    @Test
    void aNegativeBeePollenStatFloorsAtZeroRatherThanDebitingTheTrip() {
        this.owner = player(Map.of(BeeStatNames.BEE_POLLEN, -1.0));

        flyToTarget();

        assertEquals(0.0, this.owner.getPollen(), 1e-9, "floored, not debited");
    }

    /**
     * Both halves of the perk multiplier, measured as deliveries rather than read off a constant.
     *
     * <p>This replaced a pin on {@code ServerBeeGatherHandler.POLLEN_PERK_MULTIPLIER == 1.0}, which
     * was true for two waves because nothing could hold the string {@code "double_pollen"} and the
     * class said so in a comment. The perk slice gave {@code configs/perk.yml} the name and this
     * handler the lookup, so the constant is the monolith's {@code 4} and the pin had to become an
     * assertion about what a player banks.
     *
     * <p>It is strictly stronger than what it replaces on both ends. The old test proved the
     * no-perk branch was exact ({@code 1 x BEE_POLLEN 1 x TRIP == TRIP}); this keeps that and adds
     * the branch the monolith actually shipped, so a {@code 4} that was never applied, applied twice,
     * or applied to the wrong side of {@code BEE_POLLEN} each fail here. A constant assertion could
     * not: {@code 1D} and {@code 4D} were both "the constant".
     *
     * <p>The perk is granted by putting a platform {@link dev.matswuuu.simulator.game.perk.Perk} in
     * the player's set, which is what {@code PerkService.initializePerks} leaves behind. The full
     * route — a purchased donate id through the platform's own service and the shipped config — is
     * {@code dev.matswuuu.simulator.beeswarm.perk.BssPerkWiringTest}'s; this is the handler's own
     * contract, and the two are deliberately not the same test.
     */
    @Test
    void theDoublePollenPerkMultipliesTheTripAndItsAbsenceLeavesItExact() {
        assertEquals(4.0, ServerBeeGatherHandler.POLLEN_PERK_MULTIPLIER, 0.0,
                "the public constant is the monolith's 4D, kept so a balance change is visible in one "
                        + "place. Nothing in production reads it - the lookup goes through BssPerk - so "
                        + "without this assertion it could drift from the value actually applied and no "
                        + "test would notice, which is the same 'a constant nobody reads' trap "
                        + "BssPerkWiringTest.speedWalkIsDeclaredAndInertAndSaysWhy is about");
        assertEquals(1.0, ServerBeeGatherHandler.pollenPerkMultiplier(this.owner), 0.0,
                "no perk, so the monolith's 1D branch - kept as an explicit 1 rather than a skipped "
                        + "multiplication");

        flyToTarget();

        assertEquals(TRIP, this.owner.getPollen(), 1e-9,
                "1 x BEE_POLLEN 1 x TRIP is TRIP, so the multiplication is exact rather than skipped");

        // The other branch, on a second player so the first one's bank is not the baseline.
        this.owner = player(Map.of());
        dev.matswuuu.simulator.game.perk.Perk perk =
                new dev.matswuuu.simulator.game.perk.Perk();
        perk.setName(BssPerk.DOUBLE_POLLEN);
        this.owner.getPerks().add(perk);

        assertEquals(4.0, ServerBeeGatherHandler.pollenPerkMultiplier(this.owner), 0.0,
                "and the monolith's DOUBLE_POLLEN 4D for a player who holds it");

        flyToTarget();

        assertEquals(4.0 * TRIP, this.owner.getPollen(), 1e-9,
                "the same trip banks four times as much, so the multiplier is applied to the priced "
                        + "trip rather than skipped, doubled, or applied before BEE_POLLEN");
    }

    /**
     * A block no field covers is dropped, exactly as the monolith's {@code if (flowerBlock == null)
     * return}.
     *
     * <p>Reachable, not defensive: the search only offers a block {@code isPollen} accepted, and the
     * field covering it is configured against a named world, so a field in another world from the
     * player's is a cell the search can pick and the lookup cannot resolve.
     */
    @Test
    void aBlockInNoFieldDeliversNothingAndDoesNotThrow() {
        ServerBeeGatherHandler gather = handler(new FixedGatherAmount(TRIP), this::resolve);

        assertDoesNotThrow(() -> gather.gather(PLAYER_ID, 0, new V3(500, 64, 500)),
                "an unresolvable block is a dropped trip, not a broken tick");
        assertEquals(0.0, this.owner.getPollen(), 1e-9);
    }

    /**
     * A player who logged out between choosing the target and delivering it is a normal race, not a
     * crash.
     *
     * <p>The tick loop re-reads the player every tick, so the only way to be here is that the quit
     * landed inside the 36 arrivals. Dropping the trip is what the monolith's
     * {@code GamePlayerUtil.getGamePlayer} returning nothing would have done, and
     * {@code makeHoney} treats the identical race the identical way.
     *
     * <p>Both lookups are checked, because both can be the one that misses: the {@code BeeSwarmPlayer}
     * may be gone while the Bukkit player lingers through the quit event, and the reverse.
     */
    @Test
    void aLoggedOutPlayerDropsTheTripRatherThanThrowing() {
        ServerBeeGatherHandler noOwner = handler(new FixedGatherAmount(TRIP), id -> null);
        assertDoesNotThrow(() -> noOwner.gather(PLAYER_ID, 0, FIELD_MID),
                "no SimulatorPlayer resolves");

        ServerBeeGatherHandler noBukkit = new ServerBeeGatherHandler(
                this.controller, this.fields, this.funnel, new FixedGatherAmount(TRIP),
                this::resolve, gathered -> { }) {
            @Override
            protected Player player(UUID playerId) {
                return null;
            }
        };
        assertDoesNotThrow(() -> noBukkit.gather(PLAYER_ID, 0, FIELD_MID),
                "no Bukkit player to take a World from");

        assertEquals(0.0, this.owner.getPollen(), 1e-9, "and neither race banks anything");
    }

    // ---------------------------------------------------------------- the wiring

    /**
     * The handler is in the chain without the controller having been told.
     *
     * <p>{@code BeeGatherHandler}'s constructor registers it, so a handler that did not would be
     * silently absent rather than loudly missing — which on a live server looks exactly like "bees
     * fly out and never come back". The composition root's {@code new} line is the whole
     * registration.
     */
    @Test
    void theHandlerRegistersItselfIntoTheChain() {
        TestBees.StubController fresh = new TestBees.StubController();
        ServerBeeGatherHandler gather = new ServerBeeGatherHandler(
                fresh, this.fields, this.funnel, new FixedGatherAmount(TRIP), this::resolve,
                gathered -> { });

        assertSame(gather, fresh.getHandler(BeeGatherHandler.class),
                "BeeEntityController.move walks this chain, so an unregistered handler is a bee "
                        + "that orbits the player and never gathers");
    }

    // ---------------------------------------------------------------- the shipped amount

    /**
     * THE replacement for the old refusal test, and strictly stronger: it was
     * {@code theShippedSourceRefusesByNameRatherThanPayingNothing}, which proved the shipped source
     * threw because {@code beeType.yml} was missing. That claim is gone because the config is here,
     * so this asserts the positive one instead — the shipped source answers the monolith's own number,
     * read off the shipped catalogue, at two levels and two species.
     *
     * <p>Two species and two levels on purpose. One species pins the config lookup and the level
     * scaling together, and a species whose base is 2 with a level curve would leave a mutation of
     * either half invisible: {@code (int)(2 * 3)} and {@code (int)(20 * 3)} differ only in which
     * number was read, and a {@code PRODUCTION_PERCENT} of 0 would still produce the level-1 case.
     */
    @Test
    void theShippedSourceAnswersTheMonolithsNumberForTheBeesType() {
        BeeTypeAmounts shipped = new BeeTypeAmounts(BssTestConfigs.beeTypeConfig());

        assertEquals(BeeUtil.MAX_LEVEL, BeeUtil.getBeeLevel(BOND_AT_MAX_LEVEL),
                "the constant this test's second figure is built from has to BE the maximum level, "
                        + "or the curve is not what the arithmetic below claims");

        // `basic` carries gatherAmount 2 in the monolith's beeType.yml, and GATHER_PERCENT is 0.1.
        assertEquals(2.0, shipped.gatherAmount(beeOf("basic", 0L), 0), 1e-9,
                "a level-1 basic bee gathers (int)(2 * 1.1) truncated = 2, which is the monolith's "
                        + "BeeUtil.getAmount(1, false, 2, 0.1, 0.25)");
        assertEquals(10.0, shipped.gatherAmount(beeOf("basic", BOND_AT_MAX_LEVEL), 0), 1e-9,
                "and at level " + BeeUtil.MAX_LEVEL + " it is (int)(2 * 5.4) = 10, so the 0.1 level "
                        + "step is read rather than a constant");

        // `bear` carries gatherAmount 10 — five times `basic` — so a lookup that returned the wrong
        // bee type would be caught even at level 1, where the curve multiplies by 1.1.
        assertEquals(11.0, shipped.gatherAmount(beeOf("bear", 0L), 0), 1e-9,
                "a level-1 bear gathers (int)(10 * 1.1) = 11, so the species' own gatherAmount was "
                        + "read rather than a default");
    }

    /**
     * The shipped source's remaining failure is a bee whose species the catalogue lost, and it is
     * <b>louder than the placeholder it replaced</b>: the old source threw on every call naming a
     * missing file, this one throws naming the specific species, and only when it happens.
     *
     * <p>This is the old {@code theRefusalSurfacesOutOfTheDeliveryRatherThanBeingAbsorbed}, kept and
     * re-pointed. That test proved a throw escaped the delivery rather than being absorbed into a
     * silent zero; the property it was protecting — a lost trip must be loud — still needs protecting,
     * and the failure that can cause it now is a config that shrank under a saved player rather than
     * a config that was never written. {@code BssBeeTypeConfig.requireByName} is what raises it.
     */
    @Test
    void aBeeWhoseTypeTheCatalogueLostFailsTheDeliveryLoudlyRatherThanPayingNothing() {
        this.owner = player(Map.of());
        this.owner.getBees().set(0, new BeeSwarmPlayer.BeeEntry("a-bee-that-no-longer-exists", 1, 0L));
        ServerBeeGatherHandler gather = handler(new BeeTypeAmounts(BssTestConfigs.beeTypeConfig()),
                this::resolve);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> flyToTarget(gather),
                "the throw has to escape the delivery, not be caught and turned into a zero");

        assertTrue(thrown.getMessage().contains("a-bee-that-no-longer-exists"), thrown.getMessage());
        assertEquals(0.0, this.owner.getPollen(), 1e-9,
                "the trip is lost, but it is lost loudly - ServerBeeEntityController.tick catches "
                        + "per bee and logs, rather than the whole tick aborting");
    }

    /** A single-bee player holding a bee of {@code type} at {@code bond}. */
    private BeeSwarmPlayer beeOf(String type, long bond) {
        BeeSwarmPlayer owner = player(Map.of());
        owner.getBees().set(0, new BeeSwarmPlayer.BeeEntry(type, 1, bond));
        return owner;
    }

    /**
     * Why the source throws rather than answering zero — checked against the real handler rather
     * than asserted in a comment.
     *
     * <p>This is the gather-side twin of {@code BeeSwarmWiringTest.aZeroProductionSourcePaysNothingOnEverySpin},
     * and the cost is higher: by the time the amount is asked for, the bee has already flown the
     * search and all 36 arrivals, so a zero banks nothing for the whole flight.
     */
    @Test
    void aZeroGatherAmountWouldBobAndDeliverNothingForever() {
        flyToTarget(handler(new FixedGatherAmount(0.0), this::resolve));

        assertEquals(0.0, this.owner.getPollen(), 1e-9,
                "a placeholder zero would make every bee on the server fly the full 36-arrival bob and "
                        + "deliver nothing, without logging");
    }

    // ---------------------------------------------------------------- the fixture

    /**
     * Flies one bee to the block the search picks and then completes the bob, so the delivery lands.
     *
     * <p>The arrival count is a fixture, not a claim: {@code BeeGatherHandlerTest} is where 36 is
     * pinned, along with the pitch ramp and the window.
     */
    private TestBees.StubBee flyToTarget() {
        return flyToTarget(handler(new FixedGatherAmount(TRIP), this::resolve));
    }

    private TestBees.StubBee flyToTarget(ServerBeeGatherHandler gather) {
        TestBees.StubBee bee = new TestBees.StubBee();
        V3 target = gather.handle(PLAYER_ID, 0, bee);
        assertNotNull(target, "the search must pick the field's block for this test to mean anything");
        bee.setPosition(target.copy());
        bee.setTarget(target.copy());
        for (int arrival = 1; arrival <= 36; arrival++) {
            gather.handle(PLAYER_ID, 0, bee);
        }
        return bee;
    }

    /**
     * The handler under test, with the one Bukkit call replaced.
     *
     * <p>Only {@code player(UUID)} is overridden, for the same reason
     * {@code ServerBeeEntityController.player(UUID)} and {@code BeeGatherHandler.now()} are
     * overridable: it is the only method that needs a live server, and a test that exercised the
     * rest must not be forced to stand one up. Everything else — the {@code Location} it builds, the
     * {@link FieldService} lookup, the pricing and the delivery — is production code.
     */
    private ServerBeeGatherHandler handler(BeeGatherAmountSource amount, Function<UUID, BeeSwarmPlayer> lookup) {
        return new ServerBeeGatherHandler(this.controller, this.fields, this.funnel, amount, lookup,
                gathered -> { }) {
            @Override
            protected Player player(UUID playerId) {
                return bukkitPlayer;
            }
        };
    }

    private BeeSwarmPlayer resolve(UUID playerId) {
        return PLAYER_ID.equals(playerId) ? this.owner : null;
    }

    /**
     * A player with every stat the delivery and the funnel read registered.
     *
     * <p>Defaults are the shipped {@code stat.yml} values where they exist and {@code 0} where a
     * zero is the meaningful reading — {@code INSTANT_CONVERSION} and {@code GOO} at {@code 0} mean
     * "convert none", so the assertions here are about the trip rather than about the conversion
     * chain, which {@code PollenManagerChainTest} owns. {@link #CAPACITY} is the exception: the
     * shipped value is {@code 0.0}, which would make the first capacity clamp refuse every delivery.
     */
    private static BeeSwarmPlayer player(Map<String, Double> overrides) {
        Map<String, Double> values = new HashMap<>();
        values.put(BeeStatNames.CAPACITY, CAPACITY);
        values.put(BeeStatNames.BEE_POLLEN, 1.0);
        values.put(BeeStatNames.POLLEN, 1.0);
        values.put(BeeStatNames.pollen(PollenColor.WHITE), 1.0);
        values.put(BeeStatNames.HONEY_PER_POLLEN, 1.0);
        values.put(BeeStatNames.CRITICAL_CHANCE, 0.0);
        values.put(BeeStatNames.SUPER_CRITICAL_CHANCE, 0.0);
        values.putAll(overrides);

        BeeSwarmPlayer built = new BeeSwarmPlayer(PLAYER_ID);
        for (String name : FLAT_NAMES) {
            built.registerStat(flat(name, values.getOrDefault(name, 0.0)));
        }
        for (String name : PERCENT_NAMES) {
            built.registerStat(percent(name, values.getOrDefault(name, 0.0)));
        }
        // One bee, because the field's beesRequired is 1 and PollenManager refuses a player who does
        // not clear that gate.
        built.getBees().add(new BeeSwarmPlayer.BeeEntry("ordinary", 1, 0L));
        return built;
    }

    private static FlatStat flat(String name, double value) {
        FlatStat stat = new FlatStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    private static PercentStat percent(String name, double value) {
        PercentStat stat = new PercentStat();
        stat.setName(name);
        stat.setValue(value);
        return stat;
    }

    /**
     * A {@code Random} that always rolls {@code 0.5}.
     *
     * <p>{@code CalculationUtil.crit} skips a crit when {@code roll > chance}, and this exceeds both
     * shipped chances, so no delivery is a coin flip and every absolute number below is also a
     * statement that no crit happened.
     */
    private static final class FixedRoll extends Random {

        @Override
        public double nextDouble() {
            return 0.5;
        }

    }

    /**
     * The per-bee gather amount as a fixture, standing in for nothing.
     *
     * <p>It used to stand in for the unported {@code beeType.yml}, which is why it is a named class
     * rather than a lambda — {@code (player, index) -> 0} is indistinguishable from a deliberate
     * balance decision, and the test that documents the difference
     * ({@link #aZeroGatherAmountWouldBobAndDeliverNothingForever()}) needs to say which one it holds.
     * That argument still holds now that the config is ported: the zero fixture is the one under
     * suspicion, and it has to be nameable as a fixture to be nameable as a suspect.
     */
    private static final class FixedGatherAmount implements BeeGatherAmountSource {

        private final double amount;

        private FixedGatherAmount(double amount) {
            this.amount = amount;
        }

        @Override
        public double gatherAmount(BeeSwarmPlayer player, int beeIndex) {
            return this.amount;
        }

    }

}
