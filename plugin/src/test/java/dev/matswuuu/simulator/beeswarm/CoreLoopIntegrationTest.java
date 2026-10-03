package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bee.BeeGatherAmountSource;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.BeeTypeAmounts;
import dev.matswuuu.simulator.beeswarm.bee.GatheredBee;
import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.ServerBeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.hive.BeeProductionSource;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotSource;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.CollectedPollenData;
import dev.matswuuu.simulator.beeswarm.user.PollenCalculation;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.user.PollenSource;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;

/**
 * The Wave 1 gate: <b>pollen reaches the funnel, and the conversion arithmetic is right.</b>
 *
 * <p>Everything below is production code except where a name says otherwise. A real
 * {@link FieldService} over a real field, a real {@link PollenManager}, a real
 * {@link ServerBeeEntityController} with both handlers registered in its chain, a real
 * {@link PollenConversionService}, and a real {@link ServerBee} flying at the real
 * {@link dev.matswuuu.simulator.beeswarm.util.BeeUtil} speed through the real
 * {@link BeeEntityController#move} interpolation over a real {@link BeeSwarmPlayer} with real
 * {@link FlatStat}/{@link PercentStat} registrations on the platform's own stat cache.
 *
 * <h2>What this deliberately does not prove</h2>
 *
 * <ul>
 *   <li><b>It is not a boot.</b> A live server cannot be reached from this host: CoreAPI's
 *       {@code ISocketClient.waitForHandshake()} blocks on a tower this environment cannot resolve.
 *       So this is a JVM-level proof of the loop's arithmetic and wiring. Nothing here shows that
 *       {@code BeeSwarmSimulatorModule} boots, that {@code plugin.yml} loads, or that Bukkit
 *       schedules {@link ServerBeeEntityController#start} - {@code ConfigResourcesTest} covers the
 *       config half of that and records the same limit in its own javadoc.</li>
 *   <li><b>It is a full round trip, and both handlers are production.</b> The gate used to stand a
 *       {@code ServerGatherSeam} in for a class that did not exist; it now drives the real
 *       {@link dev.matswuuu.simulator.beeswarm.bee.handler.ServerBeeGatherHandler}, so the search,
 *       the flight, the 36-arrival bob, the resolution back to a {@link FlowerBlock}, the pricing by
 *       {@code BEE_POLLEN} and the collection are all the code a live server runs. The substituted
 *       input on this side is the trip's worth, and only that.</li>
 *   <li><b>The bee's two per-type amounts are substituted</b>: {@link FixedProduction} for the hive
 *       and {@link FixedGatherAmount} for the gather. Both come from {@code beeType.yml}, which this
 *       project's Wave 2 egg slice ported — the shipped {@link BeeTypeAmounts} answers both, and
 *       {@link #theProductionAmountIsTheOnlySubstitutionAndTheShippedSourcePaysTheMonolithsNumbers()}
 *       keeps the hive half of the substitution honest by measuring the real one beside it. The
 *       substitutes remain because this gate's job is to make a batch a pure arrival count, and a
 *       catalogue lookup per bee would not be.</li>
 *   <li><b>The roster bookkeeping around the loop is not here.</b> The gate drives
 *       {@link BeeEntityController#move}, which is the per-bee body of the package-private
 *       {@code ServerBeeEntityController.tick}, because that method is not visible from this package.
 *       The reconciliation and the flight-state pruning around it are
 *       {@code ServerBeeEntityControllerTest}'s subject, not this one's.</li>
 *   <li><b>The hive slot is the player's own position.</b> {@code WorldHiveSlots} puts it somewhere
 *       else, so no flight to or from a slot is exercised. That keeps a batch a pure arrival count,
 *       which is the quantity the 20 Hz change is settled on; the travel rate itself is
 *       {@code TickCompensationTest}'s subject, though {@link #TRAVEL_TICKS} below does pin the
 *       gather side of it.</li>
 * </ul>
 *
 * <h2>Four things here look like failures and are not</h2>
 *
 * <ol>
 *   <li><b>{@code CAPACITY} ships at {@code 0.0}</b>, so a fresh player collects nothing: every
 *       {@code collectPollen} call hits the first capacity clamp. The real curve arrives with the
 *       amulets and boosters of a later wave, so the fixture <em>grants</em> a capacity and
 *       {@link #aFreshPlayerWithTheShippedCapacityCollectsNothing()} pins the clamp that makes the
 *       shipped zero mean something.</li>
 *   <li><b>{@code POLLEN_COLLECT} ships at {@code 0.0}</b> too. It is the net's per-swing stat, and
 *       {@link PollenManager} never reads it - a bee's trip is worth whatever the caller put in the
 *       {@link PollenCalculation} - so a zero there is inert on this path.
 *       {@link #theGatherPathReadsTheCallersTripValueAndNotPollenCollect()} says so.</li>
 *   <li><b>The hive's TRIGGER is still unreachable.</b> The only caller of {@code setConverting} is
 *       {@code ServerBeeHiveHandler.setConverting} itself, which nothing calls — the unbuilt
 *       {@code HiveManager} and its {@code hiveconvert} zone. That was the one thing this gate could
 *       not reach, and it still cannot; what the bee-type slice changed is that everything downstream
 *       of it now works, so the day the zone lands there is a wired path rather than a thrown one.</li>
 *   <li><b>No fixture here holds a perk.</b> The monolith's {@code Perk.DOUBLE_POLLEN} makes a trip
 *       {@code x4}, and {@code ServerBeeGatherHandler.pollenPerkMultiplier} now asks per player —
 *       but none of these fixtures is granted one, so every absolute pollen figure below is "what
 *       the monolith paid a player with no perk".
 *       {@code ServerBeeGatherHandlerTest.theDoublePollenPerkMultipliesTheTripAndItsAbsenceLeavesItExact}
 *       measures both branches, and {@code dev.matswuuu.simulator.beeswarm.perk.BssPerkWiringTest}
 *       drives them with a perk the platform's own {@code PerkService} granted.</li>
 * </ol>
 *
 * <h2>Two arrival counts this gate exists to pin</h2>
 *
 * <p>Both cycles are gated on the number of times a bee <em>reaches</em> a target, and an arrival
 * costs one tick however far that tick carried the bee. The 40 Hz to 20 Hz change therefore divides
 * income and {@link ServerBeeEntityController#STEP} reaches neither count; the compensation lives in
 * two frozen constants instead. Both counts are <em>measured</em> out of the running chain here, not
 * read off the constants:
 *
 * <ul>
 *   <li><b>The hive: {@link BeeHiveHandler#YAW_PER_LANDING} is 14, so one 720 degree batch is
 *       {@code ceil(720 / 14)} = 52 landings</b> - 2.6 s at 20 Hz against the monolith's 103
 *       landings at 40 Hz, or 2.575 s. Pinned by
 *       {@link #aHiveBatchIsFiftyTwoLandingsAndFiftyThreeTicks()}, which measures the landings rather
 *       than deriving them.</li>
 *   <li><b>Gathering: 36 arrivals inside {@link BeeGatherHandler#GATHER_WINDOW_MILLIS} = 6000 ms.</b>
 *       Pinned by {@link #aGatherCostsThirtySixArrivalsAndTheWholeTripFitsInsideTheWindow()}, which
 *       measures the arrivals and pins the 26 ticks of flight that reach them.</li>
 * </ul>
 *
 * <p><b>How each count is measured matters, and the obvious observable is a trap.</b> The yaw the
 * chain leaves on the bee is {@code d * (ceil(720 / d) - 1)}, which is 714 for every {@code d} from
 * 6 to 102 - including the monolith's 7 - so it cannot pin the constant it is a function of. The
 * count of slot lookups is {@code ceil(720 / d) - 1}, which is 51 at 14 and 102 at 7, and
 * {@code ceil(720 / d) - 1 == 51} has exactly one integer solution. If a future change makes one of
 * these numbers move, the constant is what moved; do not adjust the expectation to match it.
 */
class CoreLoopIntegrationTest {

    private static final double EPSILON = 1e-9;
    private static final UUID PLAYER_ID = new UUID(0xB33, 14L);
    private static final String WORLD = "gate-world";
    private static final String FIELD = "gate-field";
    private static final V3 PLAYER_POSITION = new V3(0, 64, 0);

    /**
     * What one bee's trip is worth: the stand-in for the unported bee-type {@code gatherAmount},
     * and the only substituted input on the gather side.
     */
    private static final double TRIP = 10.0;

    /**
     * What one bee's completed spin is worth: the monolith's ordinary-bee {@code productionAmount},
     * and the only substituted input on the hive side.
     */
    private static final double PRODUCTION = 20.0;

    /**
     * The capacity the fixture grants, because the shipped one is {@code 0.0}.
     *
     * <p>Deliberately enormous. A capacity is only reachable as a <em>clamp</em> if some player is
     * near it, and the two clamp cases ask for the capacity they need rather than reusing this.
     */
    private static final double CAPACITY = 1e6;

    /**
     * The gather window as a <b>tick budget</b>, as a literal: {@code 6 s x 20 Hz}.
     *
     * <p>Written out rather than read from {@link BeeGatherHandler#GATHER_WINDOW_MILLIS}, so a test
     * that derived its own bound from the constant it is testing could not fail - the same discipline
     * {@code BeeGatherHandlerTest.theWindowIsSixSecondsWide} uses for its boundary offsets.
     *
     * <p><b>It is a budget, not the deadline.</b> The gate does not override
     * {@link BeeGatherHandler#now()}, so the handler's real expiry check runs against wall clock while
     * the gate's 62 iterations finish in microseconds - the window can never expire here. What this
     * literal <em>is</em> a pin on is the tick arithmetic: a trip whose search, flight and 36 arrivals
     * stop fitting in 6 s worth of ticks at 20 Hz would not fit the real window either, and the
     * actual expiry behaviour is {@code BeeGatherHandlerTest}'s, with an overridden clock.
     *
     * <p>The 20 Hz it encodes is asserted against
     * {@link ServerBeeEntityController#PERIOD_TICKS} inside
     * {@link #aGatherCostsThirtySixArrivalsAndTheWholeTripFitsInsideTheWindow()}, so the budget and the
     * cadence cannot drift apart inside this file.
     */
    private static final int WINDOW_TICKS = 120;

    /**
     * Ticks a bee spends flying from the player to the block the gather search picks: 9.9 blocks with
     * a level-1 bee at the shipped step.
     *
     * <p>Measured, not derived, and now <b>pinned</b>. The first version of this class left it
     * unpinned - only the 36 arrivals were asserted and the travel was reported - which left 58 ticks
     * of slack where a bee taking twice as long to arrive would still have passed. That slack is what
     * let {@link ServerBeeEntityController#STEP} go back to the monolith's {@code 0.5F} without this
     * gate noticing; {@code TickCompensationTest} caught it, this class did not.
     */
    private static final int TRAVEL_TICKS = 26;

    /**
     * Ticks for the whole trip: {@link #TRAVEL_TICKS} of flight plus the 36 arrivals, measured from
     * the first tick the gate drives to the tick the delivery lands on.
     */
    private static final int TRIP_TICKS = TRAVEL_TICKS + 36;

    private FieldService fields;
    private PollenManager funnel;
    private Gate gate;

    @BeforeEach
    void setUp() {
        // The gather search picks its cell out of a global three-second bucket
        // (TimeRandomUtils), so the clock is pinned for the same reason BeeGatherHandlerTest pins
        // it: the field below is planted where the search looks, and without a pin a three-second
        // boundary mid-test would re-pick a cell that holds no flower.
        TestBees.pinClock();

        this.fields = new FieldService(TestWorldIds.NAMED, List.of(
                new Field(FIELD,
                        1,                                  // beesRequired
                        0,                                  // capped at stage 0, so one value per flower
                        FieldColor.WHITE,
                        Map.of(PollenColor.WHITE, 100.0),
                        new FieldArea(WORLD, searchTarget(), 1, 0))));
        this.funnel = new PollenManager(this.fields, new FixedRoll(), TestBridges.recording());
        // A stage-0 field starts its flowers at a third of a full one, which is what makes every
        // flower in it worth the same. The gate wants a full one, so the reservoir has all three of
        // its steps to spend: three default-cost collections empty a flower.
        FlowerBlock target = this.fields.getFlowerBlock(locationAt(searchTarget()));
        assertNotNull(target, "the gate's field must cover the block the gather search picks");
        target.setValue(FlowerBlock.MAX_VALUE);
        this.gate = newGate(Map.of());
    }

    @AfterEach
    void tearDown() {
        TestBees.releaseClock();
    }

    // ---------------------------------------------------------------- the loop

    /**
     * The gate's own case, end to end and then some: three bee trips become 30 banked pollen, and
     * two hive batches turn that into 30 honey and stop themselves.
     *
     * <p>Everything asserted here is a fact the loop cannot hold unless several independent pieces
     * are right at once:
     *
     * <ul>
     *   <li>the search has to find a real flower of a real field through {@code isPollen};</li>
     *   <li>the bee has to fly there and complete the whole 36-arrival bob;</li>
     *   <li>the seam has to resolve the block back through {@link FieldService} and the funnel has
     *       to bank the trip;</li>
     *   <li>the flower has to be spent a regrowth step at a time, so a full one empties on the third
     *       trip - the three-stage reservoir that {@code DEFAULT_FLOWER_DECREASE} is a pollen amount
     *       for;</li>
     *   <li>the hive has to spin 52 landings per batch, ask the production seam, clamp the conversion
     *       to what is in the bank, pay honey, drain pollen, and stop itself when the bank empties;</li>
     *   <li>and the gather must <em>not</em> run while the hive holds the bee, which is why three
     *       deliveries is still three after two batches.</li>
     * </ul>
     *
     * <p>At {@code CONVERT_RATE} 1 and {@code HONEY_PER_POLLEN} 1 a hive allowed to finish converts
     * the whole bank: 30 pollen in, 30 honey out. The 250 the fourth clause buys is the interesting
     * half - the bank never held 20 + 20, so the second batch paid only the 10 that was left, which
     * is the {@code Math.min(production, available)} clamp and nothing else.
     */
    @Test
    void threeBeeTripsBecomeTheHoneyTheyAreWorth() {
        for (int trip = 1; trip <= 3; trip++) {
            int expected = trip;
            int ticks = this.gate.runUntil(
                    () -> this.gate.delivered.deliveries.size() == expected, 400, "bee trip " + expected);

            assertEquals(68F, this.gate.delivered.lastBobPitch, 0.0,
                    "trip " + expected + " must have cost the whole 36-arrival bob");
            assertEquals(FlowerBlock.MAX_VALUE - trip * FlowerBlock.increaseStep(),
                    this.gate.flower().getValue(), EPSILON,
                    "trip " + trip + " spends exactly one regrowth step of the flower");
            assertTrue(ticks <= WINDOW_TICKS,
                    "trip " + trip + " took " + ticks + " ticks against a " + WINDOW_TICKS
                            + "-tick window");
        }

        assertEquals(0.0, this.gate.flower().getValue(), EPSILON,
                "three default-cost collections empty a full flower");
        assertFalse(this.gate.flower().hasFlower());
        assertEquals(3 * TRIP, this.gate.player.getPollen(), EPSILON, "three trips banked");
        assertEquals(0.0, this.gate.player.getHoney(), EPSILON,
                "INSTANT_CONVERSION ships at 0.0, so a trip pays pollen and no honey");

        this.gate.hive.setConverting(PLAYER_ID, true);
        this.gate.runUntil(() -> this.gate.production.asked.size() == 2, 600, "two hive batches");

        assertEquals(2, this.gate.production.asked.size(), "one payout per completed 720 degree turn");
        assertEquals(3 * TRIP, this.gate.player.getHoney(), EPSILON,
                "20 of the 30, then the 10 that was left: the conversion is clamped to the bank, and "
                        + "at rate 1 with 1 honey per pollen a finished hive converts all of it");
        assertEquals(0.0, this.gate.player.getPollen(), EPSILON);
        assertEquals(List.of(true, false), this.gate.hive.notices,
                "the hive was started by the test and stopped itself when the bank ran dry");
        assertEquals(3, this.gate.delivered.deliveries.size(),
                "and the gather never ran while the hive held the bee, so the totals above are not "
                        + "double counted");
    }

    /**
     * The gather half on its own, and the first of the two arrival counts.
     *
     * <p>36 arrivals is not a typo and is not simplifiable: the pitch is a two-degree ramp and the
     * lean counter is only written back at the two extremes, so arrivals 1..35 climb to 70 with the
     * stored count still at 0, and the 36th takes the {@code -2} branch and collects. This measures
     * the arrivals directly - the first is the first tick that moves the bee's pitch off zero, the
     * last is the tick the delivery lands on, and nothing in between can be anything else, because a
     * tick that is not an arrival leaves the pitch where it was.
     *
     * <p><b>All three tick figures are pinned, none of them derived.</b> {@link #TRAVEL_TICKS} of
     * flight, {@link #TRIP_TICKS} for the whole trip, and the 36 arrivals - the last two as literals,
     * the first as a difference of two measured ticks. The first version of this class asserted only
     * the arrivals and left the travel as a reported observation, which meant a bee twice as slow
     * would still have passed; {@code STEP} back at the monolith's {@code 0.5F} is exactly that and
     * it did.
     *
     * <p>{@link #WINDOW_TICKS} is compared against the same total as a <b>budget</b>, not as the
     * handler's deadline - the gate does not override {@link BeeGatherHandler#now()}, so the expiry
     * check runs against wall clock and can never fire here. What the budget says is that the search,
     * the flight and the bob fit in 6 s worth of ticks at the shipped cadence; how the window behaves
     * at its boundary is {@code BeeGatherHandlerTest}'s, with an overridden clock.
     */
    @Test
    void aGatherCostsThirtySixArrivalsAndTheWholeTripFitsInsideTheWindow() {
        assertEquals(1L, ServerBeeEntityController.PERIOD_TICKS,
                "the window budget above is 6 s at 20 Hz, and 20 Hz is one Bukkit tick. If the "
                        + "cadence moves, the travel and trip figures in this class stop meaning "
                        + "anything and have to be re-derived rather than nudged");

        int firstArrival = 0;
        int delivered = 0;
        while (delivered == 0) {
            this.gate.tick();
            if (firstArrival == 0 && this.gate.bee.getPitch() != 0F) {
                firstArrival = this.gate.ticks();
            }
            if (!this.gate.delivered.deliveries.isEmpty()) {
                delivered = this.gate.ticks();
            }
            assertTrue(this.gate.ticks() <= TRIP_TICKS + 1,
                    "the trip is running past the figure this class pins: bee at "
                            + this.gate.bee.getPosition() + " targeting " + this.gate.bee.getTarget()
                            + ", flower " + this.gate.flower().getValue());
        }

        assertEquals(36, delivered - firstArrival + 1,
                "arrivals 1..35 climb two degrees each to 70 and the 36th takes the -2 branch, so a "
                        + "completed bob is 36 arrival ticks. The bob is arrival-gated, which is why "
                        + "STEP does not shorten it and why the window had to be widened instead");
        assertEquals(TRAVEL_TICKS, firstArrival - 1,
                "9.9 blocks at a level-1 bee's speed and the shipped step is 26 ticks of flight. This "
                        + "is the figure that closes the gate's one remaining blind spot: a bee twice "
                        + "as slow reaches the target in 52 and fails here");
        assertEquals(TRIP_TICKS, delivered, "and the whole trip is the flight plus the 36 arrivals");
        assertTrue(TRIP_TICKS <= WINDOW_TICKS,
                TRIP_TICKS + " ticks against a " + WINDOW_TICKS + "-tick budget: a trip that stops "
                        + "fitting in 6 s of ticks at 20 Hz would not fit the real window either, "
                        + "and the handler would drop the target and re-pick - a retry loop rather "
                        + "than merely less pollen");
        assertEquals(68F, this.gate.delivered.lastBobPitch, 0.0,
                "and the pitch the chain had reached on the delivering arrival is 70 - 2, read off "
                        + "the bee rather than restated from the handler's arithmetic");
        assertEquals(TRIP, this.gate.player.getPollen(), EPSILON,
                "and the trip landed in the bank, which is the whole point of the bob");
        assertEquals(List.of(0), this.gate.gatherAmount.asked,
                "and the amount was asked for with the bee's roster index, which is the index the "
                        + "chain ran on and the hive slot - the same 0 ServerBeeHiveHandler is given, "
                        + "so one source answering both would be answering about the same bee");
        assertEquals(6_000L, BeeGatherHandler.GATHER_WINDOW_MILLIS,
                "6 s, doubled from the monolith's 3 to buy the travel budget back at 20 Hz");
    }

    /**
     * The hive half on its own, and the second arrival count.
     *
     * <p>Two batches, both observed from the chain. <b>The landing count is measured, not inferred
     * from the constant.</b> {@link SlotCounter#queries} counts how often {@code BeeHiveHandler} asked
     * the slot source for a target, and every landing below the threshold does that while the paying
     * landing does not - so the count is exactly {@code ceil(720 / d) - 1}, which for
     * {@code d = YAW_PER_LANDING} is 51 at 14 and 102 at 7. That is the pin on the constant, and it
     * is not degenerate: {@code ceil(720 / d) - 1 == 51} admits exactly one integer {@code d} in
     * {@code 1..720}.
     *
     * <p>The tick cost is asserted too, and it is the <em>second</em> batch that is measured: after a
     * payout the bee spends one tick re-joining the slot and every tick after that is a landing, so
     * 53 ticks separate two payouts. The first batch costs one more, because a bee that has not been
     * given a target yet is not "at" anything for one tick.
     *
     * <p>52 landings at 20 Hz is 2.6 s, against the monolith's 103 at 40 Hz and 2.575 s. The
     * compensation for the halved tick rate is {@link BeeHiveHandler#YAW_PER_LANDING} and nothing
     * else: an arrival costs one tick however far that tick travelled, so no value of
     * {@link ServerBeeEntityController#STEP} reaches this count.
     */
    @Test
    void aHiveBatchIsFiftyTwoLandingsAndFiftyThreeTicks() {
        this.gate.player.setPollen(1_000_000.0);
        this.gate.hive.setConverting(PLAYER_ID, true);

        int first = this.gate.runUntil(() -> this.gate.production.asked.size() == 1, 600,
                "the first hive payout");
        int slotQueriesAtFirstPayout = this.gate.slots.queries;
        int second = this.gate.runUntil(() -> this.gate.production.asked.size() == 2, 600,
                "the second hive payout");

        assertEquals(51, this.gate.slots.queries - slotQueriesAtFirstPayout,
                "51 of the 52 landings asked the slot source where to go; the 52nd does not, because "
                        + "it is the one that crosses 720 and pays. ceil(720 / d) - 1 == 51 has "
                        + "exactly one integer solution, d = 14, so this is the assertion that pins "
                        + "YAW_PER_LANDING - and it is 102 at the monolith's 7, so it fails there");
        assertEquals(53, second,
                "a batch is 52 landings plus the one tick the bee spends re-joining its slot, which "
                        + "is the 51 slot queries above plus the paying landing and the re-join. The "
                        + "first batch took " + first + " ticks, one more, because a bee with no "
                        + "target is not at anything for its first tick");
        assertEquals(714F, this.gate.bee.getYaw(), 0.0,
                "the last yaw the chain wrote to the bee, which is d * (ceil(720/d) - 1). "
                        + "WARNING: that expression is degenerate - it is 714 for every d from 6 to "
                        + "102, including the monolith's 7 - so this line pins the chain's bookkeeping "
                        + "and its payout threshold, NOT YAW_PER_LANDING. The two assertions above are "
                        + "what pin the constant; if they are ever loosened or deleted, this line "
                        + "will stay green and that is expected");
        assertEquals(2 * PRODUCTION, this.gate.player.getHoney(), EPSILON,
                "and both batches paid, so the loop is not merely reaching the threshold");
    }

    // ---------------------------------------------------------------- the composition the hive reads

    /**
     * The payout is the two stats composed, and no constant of its own.
     *
     * <p>Three production amounts rather than one, so a hardcoded multiplier or a swapped rate cannot
     * pass: at {@code CONVERT_RATE} 1 and {@code HONEY_PER_POLLEN} 1 a batch is worth exactly the
     * bee's production and the bank pays for the difference. 5 and 250 are the two ends of the
     * monolith's range, 20 its ordinary bee.
     */
    @ParameterizedTest(name = "a batch worth {0} pays {0} honey")
    @ValueSource(doubles = {5.0, 20.0, 250.0})
    void theHivePaysProductionTimesRateTimesHoneyPerPollen(double productionAmount) {
        Gate custom = newGate(Map.of());
        custom.production.amount = productionAmount;
        custom.player.setPollen(1_000_000.0);
        custom.hive.setConverting(PLAYER_ID, true);

        custom.runUntil(() -> custom.production.asked.size() == 1, 600, "one hive payout");

        assertEquals(productionAmount, custom.player.getHoney(), EPSILON,
                "rate 1 and 1 honey per pollen make a batch worth exactly what the bee produced");
        assertEquals(1_000_000.0 - productionAmount, custom.player.getPollen(), EPSILON);
    }

    /**
     * The same run with both of the hive's stats moved off their defaults, which is the only way to
     * tell a bare multiply from a {@code 1 + value} percent at the call site.
     *
     * <p>{@code CONVERT_RATE} is declared {@code percent} and this platform's convention for a
     * percent is {@code 1 + value}, so a {@code 0.25} here is a quarter of the batch under a bare
     * read and a quarter <em>more</em> than the whole batch under the other. The expectation is the
     * bare one, because the monolith multiplied by the raw value and the shipped default of
     * {@code 1} is the number that makes the two readings differ by exactly a factor of two.
     */
    @Test
    void theHiveReadsBothOfItsStatsBareRatherThanAsAPercentBonus() {
        Gate custom = newGate(Map.of(
                BeeStatNames.CONVERT_RATE, 0.25,
                BeeStatNames.HONEY_PER_POLLEN, 2.0));
        custom.player.setPollen(1_000_000.0);
        custom.hive.setConverting(PLAYER_ID, true);

        custom.runUntil(() -> custom.production.asked.size() == 1, 600, "one hive payout");

        assertEquals(2 * PRODUCTION * 0.25, custom.player.getHoney(), EPSILON,
                "a quarter of 20 converted, to 5 pollen, and the 5 came out at 2 honey each. A "
                        + "1 + value reading of either stat gives a different number here");
    }

    // ---------------------------------------------------------------- the capacity clamps

    /**
     * The first clamp, and the reason the shipped {@code CAPACITY} of {@code 0.0} is a statement
     * rather than a bug: a player already at capacity is refused <em>before</em> any conversion, so
     * they cannot farm honey by holding the net down while full. With an empty bank and a capacity of
     * zero, {@code 0 >= 0} refuses everything, which is exactly a fresh player on the shipped config.
     *
     * <p><b>This one passes even if only one of the two clamps survives</b>, and the reason is worth
     * recording: an empty bank at a capacity of zero is also caught by the second clamp, since
     * {@code 0 + 10 > 0}. Which of the two runs first is
     * {@link #aBankAtExactlyCapacityIsRefusedOutrightAndPaysNoHoney()}'s subject - it is the only one
     * of the two that can tell them apart, and a mutation run confirmed it: disabling clamp one fails
     * that test and leaves this one green.
     */
    @Test
    void aFreshPlayerWithTheShippedCapacityCollectsNothing() {
        assertEquals(0.0, shippedDefaultValue(BeeStatNames.CAPACITY), 0.0,
                "configs/stat.yml still ships CAPACITY at 0.0, which is why this fixture grants a "
                        + "capacity instead. If this ever becomes non-zero the real curve has landed "
                        + "and the grant below can go");
        BeeSwarmPlayer fresh = player(Map.of(BeeStatNames.CAPACITY, 0.0));

        CollectedPollenData result = this.funnel.collectPollen(fresh, this.gate.flower(),
                PollenSource.BEE, PollenCalculation.fixed(TRIP));

        assertNull(result.source(), "0 >= 0 is the first capacity clamp, so this is a rejection");
        assertEquals(0.0, fresh.getPollen(), EPSILON);
        assertEquals(0.0, fresh.getHoney(), EPSILON);
    }

    /**
     * The same clamp, reached with the bank exactly full and an instant conversion that would have
     * paid honey had the collection got that far. Bank, honey and the rejection are all asserted,
     * because the clamp is only visible if the chain really is downstream of it.
     */
    @Test
    void aBankAtExactlyCapacityIsRefusedOutrightAndPaysNoHoney() {
        BeeSwarmPlayer full = player(Map.of(
                BeeStatNames.CAPACITY, 10.0,
                BeeStatNames.INSTANT_CONVERSION, 1.0));
        full.setPollen(10.0);

        CollectedPollenData result = this.funnel.collectPollen(full, this.gate.flower(),
                PollenSource.BEE, PollenCalculation.fixed(TRIP));

        assertNull(result.source(), "a full player collects nothing at all, not even the honey");
        assertEquals(10.0, full.getPollen(), EPSILON);
        assertEquals(0.0, full.getHoney(), EPSILON,
                "INSTANT_CONVERSION 1.0 would have paid 10 of honey past the clamp, so this also pins "
                        + "that the clamp runs before the chain");
    }

    /**
     * The second clamp, which is not the same check: a conversion can leave a player over capacity
     * even when the trip itself would have fitted. 9 banked against a capacity of 10 leaves room for
     * 1, and this trip is worth 50.
     */
    @Test
    void aTripThatWouldOverflowTheBankIsClampedRatherThanOverfilled() {
        BeeSwarmPlayer near = player(Map.of(BeeStatNames.CAPACITY, 10.0));
        near.setPollen(9.0);

        CollectedPollenData result = this.funnel.collectPollen(near, this.gate.flower(),
                PollenSource.BEE, PollenCalculation.fixed(50.0));

        assertNull(result.source(), "the collection is reported as a rejection");
        assertEquals(10.0, near.getPollen(), EPSILON,
                "Math.max(9, 10): the bank is capped rather than left at 59");
    }

    // ---------------------------------------------------------------- the two substituted inputs

    /**
     * A trip is worth what the caller said, not what {@code POLLEN_COLLECT} said.
     *
     * <p>{@code POLLEN_COLLECT} is the net's per-swing stat and ships at {@code 0.0}. It is not in
     * {@link BeeStatNames} - it is a Task 4b seed, declared in {@code stat.yml} so the config tree is
     * complete - and {@link PollenManager} never reads it. A bee's trip is worth whatever its caller
     * put in the {@link PollenCalculation}, which is why a bee pays out even with the net stat
     * zeroed.
     */
    @Test
    void theGatherPathReadsTheCallersTripValueAndNotPollenCollect() {
        assertEquals(0.0, shippedDefaultValue("POLLEN_COLLECT"), 0.0,
                "configs/stat.yml ships POLLEN_COLLECT at 0.0, the monolith's own value");

        CollectedPollenData result = this.funnel.collectPollen(player(Map.of()),
                this.gate.flower(), PollenSource.BEE, PollenCalculation.fixed(TRIP));

        assertEquals(TRIP, result.pollen(), EPSILON,
                "the trip is worth the caller's amount with a zeroed net stat registered, so the "
                        + "gather path does not read POLLEN_COLLECT at all");
        assertSame(PollenSource.BEE, result.source());
    }

    /**
     * The production amount is the gate's one substituted number, and the shipped source is measured
     * beside it rather than assumed.
     *
     * <p>The arithmetic half is
     * {@link #theHivePaysProductionTimesRateTimesHoneyPerPollen(double)}, which shows the gate's honey
     * moves with the substituted input and so is not reading a constant of its own. This is the
     * honesty half, and its subject changed when {@code beeType.yml} was ported: it used to assert
     * that the shipped source <em>refused</em>, because a gate that quietly used a fixed number was
     * then indistinguishable from one that had ported the config. Now the config is ported, so the
     * claim is that the gate's stand-in sits inside the band the real one spans and that the real one
     * answers the monolith's own numbers.
     *
     * <p>Partly overlaps {@code BeeSwarmWiringTest.theShippedProductionSourceAnswersTheMonolithsNumber},
     * deliberately: that one is about the wiring, this one is about what the gate stands in for. The
     * difference is that this class's {@code gate.player} has no bee in it by default — the assertion
     * below builds one, so the comparison is made through the same call the hive makes.
     */
    @Test
    void theProductionAmountIsTheOnlySubstitutionAndTheShippedSourcePaysTheMonolithsNumbers() {
        // The range, not an equality against the constant that initialises the stand-in: the
        // previous version of this line was `assertEquals(PRODUCTION, productionAmount(...))`, which
        // compares a field to its own initialiser and so can never fail however far the number drifts.
        // The monolith's ordinary bee carried 20 and its legendary diamond bee 250, so a stand-in
        // outside that band would be inventing a balance number rather than standing in for one.
        assertTrue(PRODUCTION >= 20.0 && PRODUCTION <= 250.0,
                "the gate's stand-in is " + PRODUCTION + ", which has to be inside the monolith's "
                        + "ordinary-bee-to-legendary range of 20 to 250 or it is a balance decision "
                        + "rather than a substitution");

        // And the real source, over the shipped catalogue, through the same interface the hive holds.
        // A level-1 basic bee is (int)(20 * (1 + 2 * 1)) = 60 and a level-1 diamond bee 750, so a
        // stand-in of PRODUCTION is demonstrably NOT what the configuration produces — which is the
        // point of substituting it.
        BeeProductionSource shipped = new BeeTypeAmounts(BssTestConfigs.beeTypeConfig());
        // The gate's fixture bee is called `ordinary`, which the catalogue has never heard of - which
        // is itself the assertion below. Name it `basic` first so the shipped source has something it
        // can resolve, and so the stand-in and the real source are asked the same question.
        BeeSwarmPlayer.BeeEntry bee = this.gate.player.getBees().get(0);
        String before = bee.getType();
        bee.setType("basic");
        assertEquals(60.0, shipped.productionAmount(this.gate.player, 0), EPSILON,
                "a level-1 `basic` in the monolith's beeType.yml carries productionAmount 20 and "
                        + "PRODUCTION is 2, so (int)(20 * 3) = 60. This is the number the hive pays "
                        + "per batch for this bee when it is not stubbed, and it is deliberately NOT "
                        + "PRODUCTION");
        assertEquals(PRODUCTION, this.gate.production.productionAmount(this.gate.player, 0),
                "and the stand-in is still what the gate's own batches use, so the substitution is "
                        + "visible rather than quietly equal");
        bee.setType(before);
    }

    // ---------------------------------------------------------------- the shipped configuration

    /**
     * The {@code defaultValue} {@code configs/stat.yml} gives a stat, read off the classpath.
     *
     * <p>Present so the two zeros this gate grants capacity around are <em>read</em> rather than
     * copied into a comment, which is the difference between a fact and a memory. The parse is
     * deliberately crude - one {@code - type:} entry per stat, a {@code name:} and a
     * {@code defaultValue:} in each - and it throws rather than answering {@code null}, so a
     * reshaped file surfaces here instead of quietly turning an assertion into a comparison against
     * nothing.
     */
    private static double shippedDefaultValue(String statName) {
        for (String entry : statYml().split("(?m)^\\s*- type: ")) {
            Matcher name = Pattern.compile("(?m)^\\s*name:\\s*(\\S+)\\s*$").matcher(entry);
            if (!name.find() || !statName.equals(name.group(1))) {
                continue;
            }
            Matcher value = Pattern.compile("(?m)^\\s*defaultValue:\\s*(\\S+)\\s*$").matcher(entry);
            if (!value.find()) {
                throw new IllegalStateException("configs/stat.yml declares " + statName
                        + " with no defaultValue; this gate reads the shipped defaults and cannot "
                        + "tell what the value is");
            }
            return Double.parseDouble(value.group(1));
        }
        throw new IllegalStateException("configs/stat.yml declares no stat named " + statName
                + "; the gate reads the shipped defaults and cannot check the number it grants around");
    }

    private static String statYml() {
        try (InputStream in = CoreLoopIntegrationTest.class.getResourceAsStream("/configs/stat.yml")) {
            assertNotNull(in, "configs/stat.yml must be on the :plugin test classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read configs/stat.yml off the test classpath", e);
        }
    }

    // ---------------------------------------------------------------- the fixture

    /**
     * The block the gather search picks with the clock pinned: {@link BeeEntityController#getArea(int)}
     * sorts x-then-z, so cell zero of {@code getArea(7)} is {@code (-7, 0, -7)}, and
     * {@code getTargetBlock} offsets that by the player's position at the player's own height.
     */
    private static V3 searchTarget() {
        V3 cell = BeeEntityController.getArea(7).get(0);
        assertEquals(-7.0, cell.getX(), 0.0, "getArea(7) is sorted x-then-z, so cell 0 has x = -7");
        assertEquals(-7.0, cell.getZ(), 0.0, "and z = -7, the first cell of the inner loop");
        return new V3(PLAYER_POSITION.getX() + cell.getX(), PLAYER_POSITION.getY(),
                PLAYER_POSITION.getZ() + cell.getZ());
    }

    /** A fresh controller, handlers, player and bee over {@link #fields}, for one scenario. */
    private Gate newGate(Map<String, Double> statOverrides) {
        return new Gate(this.fields, statOverrides);
    }

    /**
     * The names the shipped {@code stat.yml} declares {@code type: flat}, read as bare amounts or
     * bare multipliers. {@code HONEY_PER_POLLEN} sits here rather than with the percents: the
     * monolith multiplied by the raw value, so {@code 0} means "pay nothing" and not "double it",
     * and the declared type does not change that. See {@link BeeStatNames}.
     *
     * <p>{@code BEE_POLLEN} joins the list because the gate now drives the real gather handler,
     * which is that stat's only reader. Its shipped default is {@code 1.0}, so pinning it here at
     * {@code 1.0} keeps every pollen figure below equal to the bare trip amount — which is what
     * makes "three trips bank 30" a statement about the loop rather than about the balance.
     */
    private static final List<String> FLAT_NAMES = List.of(
            BeeStatNames.BEE_POLLEN,
            BeeStatNames.POLLEN,
            BeeStatNames.pollen(PollenColor.WHITE),
            BeeStatNames.CAPACITY,
            BeeStatNames.GOO,
            BeeStatNames.HONEY_PER_POLLEN,
            "POLLEN_COLLECT");

    /** The names it declares {@code type: percent}. Every one is read bare; see the class comment. */
    private static final List<String> PERCENT_NAMES = List.of(
            BeeStatNames.CONVERT_RATE,
            BeeStatNames.INSTANT_CONVERSION,
            BeeStatNames.instantConversion(PollenColor.WHITE),
            BeeStatNames.GOO_CONVERSION,
            BeeStatNames.CRITICAL_CHANCE,
            BeeStatNames.CRITICAL_POWER,
            BeeStatNames.SUPER_CRITICAL_CHANCE,
            BeeStatNames.SUPER_CRITICAL_POWER);

    /**
     * A player with every stat the loop reads registered, at the values {@code stat.yml} had when
     * this class was written - <b>not read from it</b>, with two deliberate exceptions.
     *
     * <p>The exceptions: {@code CAPACITY} is granted {@link #CAPACITY} rather than the shipped
     * {@code 0.0}, and {@code POLLEN_COLLECT} is left at the shipped {@code 0.0} precisely so
     * {@link #theGatherPathReadsTheCallersTripValueAndNotPollenCollect()} can read the file and prove
     * the gather path ignores it. Those two are the only numbers the gate reasons about rather than
     * asserts an arithmetic identity over.
     *
     * <p>Everything else is pinned as a literal here on purpose. Routing them through
     * {@link #shippedDefaultValue} would make a rebalance of {@code HONEY_PER_POLLEN} or
     * {@code CONVERT_RATE} fail a gate that is asserting the <em>composition</em> - that the payout is
     * production times rate times honey-per-pollen - and not the balance. A balance change should be a
     * deliberate act against these literals, where it is visible, rather than a silent drift that
     * makes a composition test fail for the wrong reason.
     *
     * <p>{@code GOO} is left at {@code 0.0} against the shipped {@code 1.4}, and that is the one
     * value that is <em>not</em> {@code stat.yml}'s. The gate's flower carries no
     * {@link FlowerStateData} for it, so {@code PollenManager} never reads the rate; pinning it at
     * {@code 1.4} would mean that if a GOO state ever did appear on this field the flagship's
     * numbers would change for a reason that has nothing to do with what it is testing.
     *
     * <p>The crit chances are {@code stat.yml}'s values too - {@code CRITICAL_CHANCE} {@code 0.0} and
     * {@code SUPER_CRITICAL_CHANCE} {@code 0.01} - and the crits are live systems rather than
     * decoration. {@link FixedRoll} returns {@code 0.5}, which exceeds both, so they do not fire, and
     * every absolute number in this class is therefore also a statement that no crit happened - which
     * a real {@code Random} would have made a dice result.
     *
     * <p>One bee, because the field's {@code beesRequired} is 1 and {@code PollenManager} refuses a
     * player who does not clear that gate.
     */
    private static BeeSwarmPlayer player(Map<String, Double> statOverrides) {
        Map<String, Double> values = new HashMap<>();
        values.put(BeeStatNames.BEE_POLLEN, 1.0);
        values.put(BeeStatNames.POLLEN, 1.0);
        values.put(BeeStatNames.pollen(PollenColor.WHITE), 1.0);
        values.put(BeeStatNames.CAPACITY, CAPACITY);
        values.put(BeeStatNames.HONEY_PER_POLLEN, 1.0);
        values.put(BeeStatNames.CONVERT_RATE, 1.0);
        values.put(BeeStatNames.SUPER_CRITICAL_CHANCE, 0.01);
        values.putAll(statOverrides);

        // withBalance(0.0): honey is a GameResource since the shop landed, so a bare player holds
        // none and every getHoney() here would read 0.0 whatever the loop earned.
        BeeSwarmPlayer built = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        for (String name : FLAT_NAMES) {
            built.registerStat(flat(name, values.getOrDefault(name, 0.0)));
        }
        for (String name : PERCENT_NAMES) {
            built.registerStat(percent(name, values.getOrDefault(name, 0.0)));
        }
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
     * A {@link Random} that always rolls {@code 0.5}.
     *
     * <p>{@code CalculationUtil.crit} skips a crit when {@code roll > chance}, so this exceeds both
     * shipped chances and never crits. Passed to the {@link PollenManager} as a constructor argument
     * for the same reason the monolith's crit roll was a parameter: a fixed number is what makes an
     * exact pollen total assertable.
     */
    private static final class FixedRoll extends Random {

        @Override
        public double nextDouble() {
            return 0.5;
        }

    }

    // ---------------------------------------------------------------- the wiring under test

    /**
     * One complete loop: the field's own controller, both handlers, a player and a bee, and the
     * tick driver.
     *
     * <p>The construction order is the composition root's and is load-bearing for the same reason it
     * is there: the controller before the conversion service, and the service before the hive
     * handler that takes it, or {@code PollenConversionService}'s drain-to-zero stop takes its "no
     * handler registered" branch on a chain that <em>is</em> wired.
     */
    private final class Gate {

        private final Controller controller;
        private final RecordingHive hive;
        private final FixedProduction production;
        private final RecordingFunnel delivered;
        private final FixedGatherAmount gatherAmount;
        private final BeeSwarmPlayer player;
        private final ServerBee bee;
        private final SlotCounter slots = new SlotCounter();
        /**
         * The gather handler's listener seam, collecting rather than discarding.
         *
         * <p>A bare {@code gathered -> { }} would compile and prove nothing, so this records: the
         * flame/bubble slice of Wave 3 is the first thing in this repository to hand the handler a
         * real listener, and the count is what says whether the {@code collected.source() != null}
         * gate fired at all. Nothing in this integration test asserts on it - it lives in
         * {@code ServerBeeGatherHandlerTest} and in the flame/bubble tests - and it is here so a
         * future reader can see what the composition root passes in production rather than a no-op
         * that reads like one.
         */
        private final List<GatheredBee> gathered = new ArrayList<>();
        private int ticks;

        /**
         * @param loopFields the field service, handed straight to the controller and the gather
         *                   handler and deliberately not stored: it is the same instance as this
         *                   class's {@code fields}, and a field that shadows it would give the two
         *                   names to one object
         */
        private Gate(FieldService loopFields, Map<String, Double> statOverrides) {
            this.controller = new Controller(loopFields);
            this.production = new FixedProduction();
            this.player = player(statOverrides);
            this.bee = new ServerBee(this.player.getBees().get(0));
            // The tick loop seeds an unseen bee at the player before its first move; so does this.
            this.bee.setPosition(PLAYER_POSITION.copy());
            Function<UUID, BeeSwarmPlayer> lookup =
                    id -> PLAYER_ID.equals(id) ? this.player : null;
            this.hive = new RecordingHive(this.controller, this.slots,
                    new PollenConversionService(this.controller, TestBridges.recording()), this.production, lookup);
            this.delivered = new RecordingFunnel(loopFields, this.bee);
            this.gatherAmount = new FixedGatherAmount();

            // The composition root's graph: the real handler, registering itself into the chain as a
            // side effect of its constructor. Only player(UUID) is replaced - the one Bukkit call -
            // so the search, the flight, the bob, the Location, the FieldService lookup, the
            // BEE_POLLEN pricing and the delivery are all production code.
            Controller wired = this.controller;
            new ServerBeeGatherHandler(this.controller, loopFields, this.delivered,
                    this.gatherAmount, lookup, this.gathered::add) {
                @Override
                protected Player player(UUID playerId) {
                    return wired.bukkitPlayer();
                }
            };
        }

        /** The block the gather search reaches, resolved through the production lookup. */
        private FlowerBlock flower() {
            FlowerBlock flower = fields.getFlowerBlock(locationAt(searchTarget()));
            assertNotNull(flower, "the gate's field must cover the block the search picks");
            return flower;
        }

        /**
         * One tick: the body of {@code ServerBeeEntityController.tick}'s per-bee loop, with the
         * shipped step.
         *
         * <p>That method is package-private in {@code dev.matswuuu.simulator.beeswarm.bee} and so is
         * not visible from here, which is why this drives {@code move} directly. Everything the
         * chain, the handlers, the funnel and the conversion service do is production code; what is
         * skipped is the roster reconciliation and the flight-state pruning around them.
         */
        private void tick() {
            this.controller.move(PLAYER_ID, 0, this.bee, ServerBeeEntityController.STEP);
            this.ticks++;
        }

        /** Ticks elapsed since this gate was built. */
        private int ticks() {
            return this.ticks;
        }

        /** Ticks until {@code done}, or fails with where the loop got stuck. */
        private int runUntil(BooleanSupplier done, int budget, String what) {
            int from = this.ticks;
            while (!done.getAsBoolean()) {
                if (this.ticks - from >= budget) {
                    fail("The gate never got as far as " + what + ": " + budget + " ticks and it had "
                            + "not happened. bank " + this.player.getPollen() + " of capacity "
                            + this.player.getCapacity() + ", honey " + this.player.getHoney()
                            + ", deliveries " + this.delivered.deliveries.size()
                            + ", payouts " + this.production.asked.size()
                            + ", flower " + this.flower().getValue()
                            + ", bee at " + this.bee.getPosition() + " targeting "
                            + this.bee.getTarget());
                }
                tick();
            }
            return this.ticks - from;
        }

    }

    /**
     * The controller, with the two world hooks answered.
     *
     * <p>{@code player(UUID)} is the same seam {@code ServerBeeEntityControllerTest} uses, so
     * {@code getPlayerPosition} runs its production implementation against a mocked Bukkit player.
     *
     * <p>{@code isPollen} is overridden rather than mocked, and that is the one place the gate
     * answers a question about the world from the field instead: the production implementation asks
     * {@code PollenBlocks} about a {@code Block}, which needs a loaded chunk and a real
     * {@code getTypeId()}, and {@code PollenBlocksTest} is that method's subject. The override is
     * <b>not</b> the same predicate on today's world, and the gate does not pretend otherwise: nothing
     * in this repository plants blocks - {@code FlowerBlock}'s own class comment says it never writes
     * to a block, and Wave 3 owns that - so the production implementation would answer {@code false}
     * at every position the gate asks about. What the override buys is that the gather search reaches
     * a real {@link FlowerBlock} of a real field instead of a stubbed boolean, which is what makes
     * the gather half an integration rather than a mock exercise. The day the world is planted, the
     * two agree; until then they do not, and the real one is the one that matters.
     */
    private static final class Controller extends ServerBeeEntityController {

        private final Player bukkit;
        private final Set<FieldPosition> planted = new HashSet<>();

        private Controller(FieldService fields) {
            for (FlowerBlock flower : fields.getFlowerBlocks()) {
                this.planted.add(flower.getPosition());
            }
            this.bukkit = mock(Player.class);
            when(this.bukkit.getLocation()).thenReturn(new Location(mock(World.class),
                    PLAYER_POSITION.getX(), PLAYER_POSITION.getY(), PLAYER_POSITION.getZ()));
            // The gather handler needs a World to build the Location it hands FieldService, and it
            // reads it off the Bukkit player rather than off isPollen - so the world has to be
            // named, not just present. Same name the flowers are keyed under. Built before the when,
            // because stubbing inside an argument expression is Mockito's unfinished-stubbing error.
            World world = namedWorld();
            when(this.bukkit.getWorld()).thenReturn(world);
        }

        @Override
        protected Player player(UUID playerId) {
            return this.bukkit;
        }

        /**
         * The mocked Bukkit player, for the gather handler's {@code player(UUID)} override.
         *
         * <p>Exposed because {@code player(UUID)} is {@code protected} on a class in another
         * package, and the anonymous {@link ServerBeeGatherHandler} this class installs is not a
         * subclass of it.
         */
        private Player bukkitPlayer() {
            return this.bukkit;
        }

        @Override
        public boolean isPollen(UUID playerId, int x, int y, int z) {
            return this.planted.contains(new FieldPosition(WORLD, x, y, z));
        }

    }

    /**
     * The real {@link ServerBeeHiveHandler}, with only {@code notifyClient} replaced.
     *
     * <p>That method is the one place the handler touches Bukkit - it pushes
     * {@code BssChannel.HIVE_CONVERT} to the client - and it is {@code protected} for exactly this
     * reason, the same seam {@code BeeGatherHandler.now()} is. Everything else is the production
     * payout path: the spin, the threshold, the production lookup, the conversion and the stop.
     *
     * <p>The slot is the player's own position, so a batch is a pure arrival count. See the class
     * comment for why that is the right trade here.
     */
    private static final class RecordingHive extends ServerBeeHiveHandler {

        private final List<Boolean> notices = new ArrayList<>();

        /**
         * The gate's landing count: how many times {@code BeeHiveHandler} has asked where the hive
         * slot is.
         *
         * <p><b>Measured, because the other observable is degenerate.</b> The handler returns the
         * slot on every tick that reaches the bottom of {@code handle}: that is every landing whose
         * yaw is still under 720, and the paying landing is the one that returns the player position
         * instead. So the count between two payouts is {@code ceil(720 / YAW_PER_LANDING) - 1} - 51
         * at the shipped 14, 102 at the monolith's 7 - which pins the constant, where the yaw the
         * bee is left holding is {@code d * (ceil(720/d) - 1)} and is 714 for both.
         *
         * <p>A named class rather than a lambda because the counter is the point: a
         * {@code index -> PLAYER_POSITION.copy()} is indistinguishable from a stub that measures
         * nothing, and the same reasoning {@code FixedProduction} gives for being a named class
         * {@code 0}. It is also a separate object for a second reason - {@code this} cannot be
         * referenced in a {@code super(...)} argument, so an inline counter method would not compile
         * where the slot source has to be passed.
         */
        private final SlotCounter slots;

        private RecordingHive(ServerBeeEntityController controller,
                              SlotCounter slots,
                              PollenConversionService conversionService,
                              BeeProductionSource beeProduction,
                              Function<UUID, BeeSwarmPlayer> lookup) {
            super(controller, slots, conversionService, beeProduction, lookup);
            this.slots = slots;
        }

        @Override
        protected void notifyClient(UUID playerId, boolean converting) {
            this.notices.add(converting);
        }

    }

    /** Where the gate's hive slot is, and how often it was asked. See {@link RecordingHive#slots}. */
    private static final class SlotCounter implements HiveSlotSource {

        private int queries;

        @Override
        public V3 position(int beeIndex) {
            this.queries++;
            // The player's own position, so a batch is a pure arrival count; see the class comment.
            return PLAYER_POSITION.copy();
        }

    }

    /**
     * The stand-in for {@code beeType.yml}'s per-bee production, recording what it was asked.
     *
     * <p>Named rather than a lambda because the counter is the claim: an anonymous
     * {@code (player, index) -> 20} is indistinguishable from a stub that measures nothing, and the
     * hive half of this gate exists to count batches. {@link FixedGatherAmount} is the same argument
     * on the gather side, and {@code theProductionAmountIsTheOnlySubstitutionAndTheShippedSourcePaysTheMonolithsNumbers}
     * is what keeps both honest against the real catalogue.
     */
    private static final class FixedProduction implements BeeProductionSource {

        private final List<Integer> asked = new ArrayList<>();
        private double amount = PRODUCTION;

        @Override
        public double productionAmount(BeeSwarmPlayer player, int beeIndex) {
            this.asked.add(beeIndex);
            return this.amount;
        }

    }

    /**
     * The stand-in for {@code beeType.yml}'s per-bee gather amount, recording what it was asked.
     *
     * <p>Only substituted input on the gather side, exactly as {@link FixedProduction} is on the hive
     * side, and for the same reason: the wave that ports the bee types replaces both. It records the
     * index it was handed so a delivery is attributable to a bee, which is the only thing the gate
     * asserts about it.
     */
    private static final class FixedGatherAmount implements BeeGatherAmountSource {

        private final List<Integer> asked = new ArrayList<>();
        private final double amount = TRIP;

        @Override
        public double gatherAmount(BeeSwarmPlayer player, int beeIndex) {
            this.asked.add(beeIndex);
            return this.amount;
        }

    }

    /**
     * The real {@link PollenManager}, with the deliveries recorded so the gate can count them.
     *
     * <p>Subclassing rather than mocking, so the whole conversion chain — the two capacity clamps,
     * {@code GOO}, the instant conversions, the crits and the flower decrease — is production code
     * underneath the record. The override hooks the four-argument {@code collectPollen} the handler
     * actually calls and delegates immediately.
     *
     * <p><b>The pitch is readable here and nowhere else.</b>
     * {@link dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler} writes the
     * descending 68 and then returns {@code null}, and a {@code null} from the chain means {@code move}
     * falls through to the swarm formation and levels the pitch back to zero in the same tick. Reading
     * the bee after the delivery always says 0.
     */
    private static final class RecordingFunnel extends PollenManager {

        private final ServerBee bee;
        private final List<CollectedPollenData> deliveries = new ArrayList<>();

        /** See above: the pitch the bee held on the arrival that delivered. */
        private double lastBobPitch = -1.0;

        private RecordingFunnel(FieldService fields, ServerBee bee) {
            super(fields, new FixedRoll(), TestBridges.recording());
            this.bee = bee;
        }

        @Override
        public CollectedPollenData collectPollen(BeeSwarmPlayer player,
                                                 FlowerBlock flowerBlock,
                                                 PollenSource source,
                                                 double collected) {
            this.lastBobPitch = this.bee.getPitch();
            CollectedPollenData data = super.collectPollen(player, flowerBlock, source, collected);
            this.deliveries.add(data);
            return data;
        }

    }

    /**
     * A Bukkit location over a mocked world, so {@link FieldService#getFlowerBlock(Location)} and
     * {@link FieldPosition#of(Location)} run the production lookup rather than a reimplementation of
     * it. The world is named, because that name is the key the service holds its flowers under.
     */
    private static Location locationAt(V3 where) {
        return new Location(namedWorld(), where.getX(), where.getY(), where.getZ());
    }

    /** The one mocked world every world-facing seam in this gate answers from. */
    private static World namedWorld() {
        World world = mock(World.class);
        when(world.getName()).thenReturn(WORLD);
        return world;
    }

}
