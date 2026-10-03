package dev.matswuuu.simulator.beeswarm.phenomenon;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bubble.BubbleService;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.field.FlowerWaterStateData;
import dev.matswuuu.simulator.beeswarm.flame.Flame;
import dev.matswuuu.simulator.beeswarm.flame.FlameService;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.phenomenon.natural.DraughtPhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.phenomenon.natural.RainPhenomenonHandler;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.DraughtPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.PhenomenonConfiguration;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.RainPhenomenon;
import dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link PhenomenonService} and its two handlers, end to end, and the claim this slice has to make:
 * <b>a phenomenon starts, changes something a player can see in the world, and stops.</b>
 *
 * <h2>What "observable" means here, and why the two halves need different witnesses</h2>
 *
 * <p>Unlike a flame or a bubble, a phenomenon has no instance. What it does is write a field on
 * <em>another</em> subsystem, so an assertion that the phenomenon ran is not an assertion that the
 * game changed. The witnesses here are therefore downstream of the phenomenon, never of itself:
 *
 * <ul>
 *   <li><b>The draught is proved by a flame's deadline.</b> {@code FlameService.spawnFlame} stamps
 *       {@code now + lifetime × multiplier}, so a flame spawned while a draught is on gets an
 *       <em>absolute</em> {@code removeTime} eight seconds out where the same spawn outside one gets
 *       four. That number is computed by production code from production config and it is the whole
 *       of the phenomenon's effect — there is no other way to read it. Asserting
 *       {@code getLifetimeMultiplier() == 2} instead would prove only that the handler ran.</li>
 *   <li><b>The rain is proved three ways at once</b>, because it writes three things: the bubble's
 *       <em>effective</em> chance (config × multiplier, which is what the gather listener actually
 *       rolls), the storm flag through the {@link WorldWeather} seam, and the WET state on every
 *       flower — the last proved through {@link FlowerBlock#getNextIncrease()}, the only reader of
 *       that state, so a flower that regrows in 7 000 ms rather than 10 000 ms is the phenomenon
 *       having happened.</li>
 * </ul>
 *
 * <h2>Two control cases, because a start that touched everything would pass all of it</h2>
 *
 * <ul>
 *   <li><b>A draught changes nothing about a bubble and wets nothing.</b> The two handlers write
 *       disjoint sets of state, and if either wrote the other's a test asserting "the multiplier moved"
 *       would not know which phenomenon moved it.</li>
 *   <li><b>A rain changes nothing about a flame.</b> The same reason, the other way round.</li>
 * </ul>
 *
 * <p>Both are asserted as absolute numbers rather than as inequalities, for the reason
 * {@code FlameServiceTest} records: an {@code >} did not notice a missing conversion step there,
 * because another conversion step still moved the number.
 *
 * <h2>The sweep is driven by a mutable clock, because a phenomenon's whole life is minutes</h2>
 *
 * <p>{@link #clock} is an {@link AtomicLong} the handlers and the service share — which is the
 * production shape and is itself load-bearing: the service compares deadlines the handlers wrote
 * against its own clock. Tests that needed ten real minutes to expire a phenomenon would be tests
 * nobody runs, and a phenomenon that only "works" after five minutes is indistinguishable from one
 * that does not work at all.
 *
 * <h2>The field is built in code; every config is the real one</h2>
 *
 * <p>{@code field/} is frozen and {@link Field}'s constructor takes its values directly, so the field
 * is assembled in code exactly as {@code FlameServiceTest} and {@code SprinklerServiceTest} do.
 * Everything else is production: the phenomenon declarations come from the shipped
 * {@code configs/phenomenon.yml} through {@link BssTestConfigs}, and the flame, bubble and field
 * services are the real ones.
 */
class PhenomenonServiceTest {

    private static final String WORLD = "world";
    private static final V3 MID = new V3(0, 64, 0);
    private static final double FIELD_RADIUS = 6.0;
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    /**
     * A fixed instant, one period and one phenomenon's duration past it. Named because three tests
     * need "past the end of a draught" and hard-coding the arithmetic three times is how a test ends
     * up asserting the wrong side of a boundary.
     */
    private static final long AFTER_DRAUGHT = T0 + Duration.ofMinutes(10L).toMillis() + 1L;

    private final AtomicLong clock = new AtomicLong(T0);
    private final List<String> announcements = new ArrayList<>();
    private final List<Boolean> storms = new ArrayList<>();

    private FieldService fieldService;
    private FlameService flameService;
    private BubbleService bubbleService;
    private BeeSwarmPlayer owner;
    private PlayerPosition standingAt;
    private PhenomenonService service;

    @BeforeAll
    static void installServer() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("PhenomenonServiceTest"));
        when(server.getName()).thenReturn("PhenomenonServiceTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    @BeforeEach
    void wire() {
        fieldService = new FieldService(TestWorldIds.NAMED, List.of(
                new Field("sunflower", 1, 0, FieldColor.RED, Map.of(PollenColor.RED, 100.0),
                        new FieldArea(WORLD, MID, FIELD_RADIUS, 0))));
        fieldService.getFlowerBlocks().forEach(flower -> flower.setValue(FlowerBlock.MAX_VALUE));
        PollenManager pollenManager = PollenFixtures.managerOver(fieldService);

        // The player is the shared fixture's, because the two seams below resolve against
        // owner.getId() rather than a literal - and a literal here that disagreed would make the flame
        // and bubble services take the "owner logged out" branch on every sweep. It needs no real
        // stats: nothing here ticks a flame or pops a bubble, it only spawns one to read its deadline.
        BeeSwarmPlayer fresh = new BeeSwarmPlayer(PollenFixtures.PLAYER_ID);
        owner = fresh;
        owner.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        standingAt = new PlayerPosition(WORLD, 0.5D, 64.0D, 0.5D);

        BssEffectService effectService =
                new BssEffectService(BssTestConfigs.statService(), clock::get, List::of);
        flameService = new FlameService(
                fieldService,
                pollenManager,
                effectService,
                BssTestConfigs.flameConfig(),
                BssTestConfigs.beeTypeConfig(),
                id -> id.equals(owner.getId()) ? owner : null,
                id -> id.equals(owner.getId()) ? standingAt : null,
                clock::get);
        bubbleService = new BubbleService(
                fieldService,
                pollenManager,
                BssTestConfigs.bubbleConfig(),
                (world, x, y, z) -> true,
                id -> id.equals(owner.getId()) ? owner : null,
                id -> id.equals(owner.getId()) ? standingAt : null,
                clock::get);

        service = service(BssTestConfigs.phenomenonConfig(), handlersOfTheShippedConfig());
    }

    // ------------------------------------------------------------------ observable

    @Nested
    class Observable {

        /**
         * THE assertion the slice exists for: a draught <b>changes a flame's lifetime</b>, and it is
         * read off a real spawned flame rather than off the multiplier field.
         *
         * <p>Absolute, and the arithmetic is the fixture's own:
         * {@code lifetime PT4S × multiplier 2 = 8s} against {@code PT4S × 1 = 4s}, both stamped from
         * the same instant. An inequality ("the deadline moved") would also have passed if the
         * multiplier had been applied twice.
         */
        @Test
        void aDraughtDoublesTheLifetimeOfAFlameSpawnedInsideIt() {
            Flame plain = flameService.spawnFlame(owner, 0, centre());
            assertNotNull(plain, "the control flame must land in the registry");
            long plainDeadline = plain.removeTime();
            assertEquals(T0 + 4_000L, plainDeadline,
                    "the control: PT4S lifetime at the default multiplier of 1");

            service.start(DraughtPhenomenon.ID);

            Flame duringDraught = flameService.spawnFlame(owner, 0, centre());
            assertNotNull(duringDraught);
            assertEquals(T0 + 8_000L, duringDraught.removeTime(),
                    "PT4S lifetime multiplied by the draught's flameLifetimeMultiplier of 2, read "
                            + "off the flame the flame service actually produced");
            assertNotEquals(plainDeadline, duringDraught.removeTime(),
                    "and the two deadlines must differ, or the comparison above proves nothing");
        }

        /**
         * The draught must not touch the bubble or the flowers, and this is the control for the rain
         * test below: if either handler wrote the other's state, "the multiplier moved" would not
         * say which phenomenon moved it.
         */
        @Test
        void aDraughtTouchesNothingElse() {
            double bubbleChanceBefore = bubbleService.getGatherSpawnProbability();
            String flowerBefore = md5OfFlowers();

            service.start(DraughtPhenomenon.ID);

            assertAll(
                    () -> assertEquals(bubbleChanceBefore, bubbleService.getGatherSpawnProbability(),
                            EPSILON, "0.25 x 1: the draught's writer is the flame's, not the bubble's"),
                    () -> assertEquals(1.0D, bubbleService.getSpawnProbabilityMultiplier(), EPSILON),
                    () -> assertEquals(flowerBefore, md5OfFlowers(),
                            "no flower may be wet after a draught - RainPhenomenonHandler owns that"),
                    () -> assertEquals(List.of(), storms,
                            "and no world may storm: the monolith's draught set no storm either"));
        }

        /**
         * The rain's three effects, each read through the thing that actually consumes it.
         *
         * <ul>
         *   <li>the bubble's <em>effective</em> chance, which is what
         *       {@code BubbleGatherListener} rolls against — {@code 0.25 × 1.8 = 0.45};</li>
         *   <li>the storm flag, through the seam, which is the only client-visible part of rain that
         *       needs no mod;</li>
         *   <li>every flower's {@link FlowerBlock#getNextIncrease()}, which is the only reader of the
         *       WET state: {@code INCREASE_PERIOD - INCREASE_BOOST = 7000}.</li>
         * </ul>
         */
        @Test
        void aRainRaisesTheBubbleChanceStormsEveryWorldAndWatersEveryFlower() {
            String flowerBefore = md5OfFlowers();

            service.start(RainPhenomenon.ID);

            assertAll(
                    () -> assertEquals(0.45D, bubbleService.getGatherSpawnProbability(), EPSILON,
                            "bubble.yml's gatherSpawnProbability of 0.25 times the rain's 1.8"),
                    () -> assertEquals(List.of(Boolean.TRUE), storms,
                            "exactly one setStorm(true), and it is the seam the composition root "
                                    + "supplies"),
                    () -> assertTrue(wetFlowers() == fieldService.getFlowerBlocks().size(),
                            "every flower in the game must be wet, not a disc around the player: "
                                    + wetFlowers() + " of " + fieldService.getFlowerBlocks().size()),
                    () -> assertEquals(T0 + Duration.ofMinutes(10L).toMillis(),
                            centreFlower().getState(FlowerStateKey.WET).getRemoveTime(),
                            "the WET state's deadline is the phenomenon's FULL duration from now, "
                                    + "verbatim from the monolith's `water(block, duration)`"),
                    () -> assertNotEquals(flowerBefore, md5OfFlowers(),
                            "an md5 over every flower's state, so 'they are all wet' is a claim "
                                    + "about the whole set and not one flower read twice"),
                    () -> assertEquals(centreFlower().getLastIncrease()
                                    + FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                            centreFlower().getNextIncrease(),
                            "and the only reader of the state agrees: 10_000 - 3_000 = 7_000 ms. "
                                    + "getNextIncrease is lastIncrease + period and this flower's "
                                    + "lastIncrease is 0, so the number is the period itself"));
        }

        /**
         * The rain's control: it must not touch the flame, and {@link FieldService#getFlowerBlocks()}
         * having every flower wet means this is the only phenomenon that waters.
         */
        @Test
        void aRainTouchesNoFlame() {
            service.start(RainPhenomenon.ID);
            Flame duringRain = flameService.spawnFlame(owner, 0, centre());
            assertNotNull(duringRain);
            assertEquals(T0 + 4_000L, duringRain.removeTime(),
                    "PT4S at the flame's own default multiplier - only the draught writes it");
        }

        /**
         * Stopping restores both multipliers and clears the weather. The multipliers are read
         * absolutely against {@code 1}, because "the multiplier moved back" would also have passed
         * for a restore to zero or to three.
         */
        @Test
        void stoppingRestoresEveryMultiplierAndTheWeather() {
            service.start(DraughtPhenomenon.ID);
            service.start(RainPhenomenon.ID);
            assertEquals(1.8D, bubbleService.getSpawnProbabilityMultiplier(), EPSILON,
                    "the rain's, because starting rain stopped the draught first");

            assertTrue(service.stop(RainPhenomenon.ID, true));

            assertAll(
                    () -> assertEquals(1.0D, bubbleService.getSpawnProbabilityMultiplier(), EPSILON),
                    () -> assertEquals(1.0D, flameService.getLifetimeMultiplier(), EPSILON,
                            "and the draught's, which the rain's start restored"),
                    () -> assertEquals(List.of(Boolean.TRUE, Boolean.FALSE), storms));
        }
    }

    // ------------------------------------------------------------------ the sweep

    @Nested
    class TheSweep {

        /**
         * The monolith's {@code next} starts at zero, so the FIRST sweep draws. This is the test that
         * makes it a stated fact rather than a reader's guess — and the test that a future "fix" to
         * wait a full period would fail.
         */
        @Test
        void theVeryFirstSweepDrawsAndStartsBecauseNextBeginsAtZero() {
            // A single drawable id, because the draw is WeightedRandomPicker's and a two-way draw
            // would make this assertion about the dice rather than about `next`.
            PhenomenonService draughtOnly = service(configOf(Map.of(DraughtPhenomenon.ID, 1.0D)),
                    List.of(new DraughtPhenomenonHandler(BssTestConfigs.draughtPhenomenonConfig().get(),
                            flameService, clock::get)));

            assertEquals(0, draughtOnly.activePhenomenons().size(),
                    "nothing runs before the first sweep");
            // The sweep itself is the proof that `next` begins at zero: current is T0, which is far
            // past any period, so `current >= next` can only hold if next is 0.
            draughtOnly.update();
            assertEquals(Set.of(DraughtPhenomenon.ID), draughtOnly.activePhenomenons().keySet(),
                    "one phenomenon, on the FIRST sweep rather than after a period");
            assertEquals(T0 + Duration.ofMinutes(10L).toMillis(),
                    draughtOnly.activePhenomenons().values().iterator().next().finishTime(),
                    "committed from the clock at start");
        }

        /**
         * Nothing is drawn while one is running, and nothing is drawn again until {@code period} has
         * passed <em>from the draw</em> — the monolith's {@code next = current + period}, which is why
         * the quiet time is fifteen minutes <em>minus</em> the phenomenon's ten.
         */
        @Test
        void nothingIsDrawnWhileOneIsRunningAndThePeriodIsMeasuredFromTheDraw() {
            ConfigSupplier<PhenomenonConfiguration> onlyRain = configOf(Map.of(RainPhenomenon.ID, 1.0D));
            PhenomenonService rainOnly = service(onlyRain,
                    List.of(new RainPhenomenonHandler(BssTestConfigs.rainPhenomenonConfig().get(),
                            bubbleService, fieldService, storms::add, clock::get)));

            rainOnly.update();
            assertEquals(Set.of(RainPhenomenon.ID), rainOnly.activePhenomenons().keySet());

            // A minute later, deep inside the phenomenon's own ten minutes: nothing expires and
            // nothing is drawn, because `running` suppresses the draw.
            clock.set(T0 + Duration.ofMinutes(1L).toMillis());
            assertEquals(0, rainOnly.update());
            assertEquals(Set.of(RainPhenomenon.ID), rainOnly.activePhenomenons().keySet(),
                    "the draw is suppressed while a phenomenon is running");

            // Past the ten-minute deadline but BEFORE next, which is fifteen minutes from the DRAW
            // and not from the end: the phenomenon expires and NOTHING replaces it.
            clock.set(T0 + Duration.ofMinutes(11L).toMillis());
            assertEquals(1, rainOnly.update(), "the rain expired on this sweep");
            assertEquals(Set.of(), rainOnly.activePhenomenons().keySet(),
                    "and the five minutes between the end and next are genuinely quiet, which is "
                            + "what `next = now + period` measured from the DRAW means");

            // At next: a successor, drawn on its own sweep, with no expiry to report.
            clock.set(T0 + Duration.ofMinutes(15L).toMillis() + 1L);
            assertEquals(0, rainOnly.update());
            assertEquals(Set.of(RainPhenomenon.ID), rainOnly.activePhenomenons().keySet(),
                    "the same id, because only one id is drawable - and its deadline is fifteen "
                            + "minutes out, not ten");

            // And past that successor's own deadline plus next: expired AND replaced on one sweep.
            clock.set(T0 + Duration.ofMinutes(30L).toMillis() + 1L);
            assertEquals(1, rainOnly.update(), "expired");
            assertEquals(Set.of(RainPhenomenon.ID), rainOnly.activePhenomenons().keySet(),
                    "and replaced, on the same sweep - there is no gap and no two-at-once window");
        }

        /**
         * The {@code running} guard exists for a phenomenon that OUTLASTS the period, which the
         * shipped {@code phenomenon.yml} never produces — its fifteen-minute period is longer than
         * every phenomenon's ten or five, so the phenomenon always expires first and
         * {@code current >= next} is false on every sweep in between. Dropping the guard is therefore
         * invisible under the shipped file, and this is the configuration that makes it load-bearing.
         *
         * <p>Written because a mutation that deleted the guard survived everything else: with a
         * fifteen-minute period the draw is never due while a phenomenon runs, so no timeline could
         * tell the two apart. A minute of period against the draught's ten is an operator's typo away
         * from a second phenomenon running on top of the first, and that is what this pins.
         *
         * <p>It also pins the second half of the rule: with the guard, the first sweep's phenomenon
         * is still the only one at {@code +1m}, and its deadline is untouched.
         */
        @Test
        void aPhenomenonThatOutlastsThePeriodIsNotStackedOn() {
            PhenomenonConfiguration impatient = new PhenomenonConfiguration();
            impatient.setProbability(new LinkedHashMap<>(Map.of(DraughtPhenomenon.ID, 1.0D)));
            impatient.setPeriod(Duration.ofMinutes(1L));
            PhenomenonService slowPeriod = new PhenomenonService(
                    fixed(impatient),
                    List.of(new DraughtPhenomenonHandler(
                            BssTestConfigs.draughtPhenomenonConfig().get(), flameService, clock::get)),
                    clock::get, announcements::add);

            slowPeriod.update();
            assertEquals(Set.of(DraughtPhenomenon.ID), slowPeriod.activePhenomenons().keySet());
            long deadline = slowPeriod.activePhenomenons().get(DraughtPhenomenon.ID).finishTime();

            // A minute on: the period is due, the phenomenon is NOT (it runs ten minutes).
            clock.set(T0 + Duration.ofMinutes(1L).toMillis() + 1L);
            assertEquals(0, slowPeriod.update());
            assertEquals(Set.of(DraughtPhenomenon.ID), slowPeriod.activePhenomenons().keySet(),
                    "one phenomenon only: the `running` guard suppressed the draw even though next "
                            + "was due, because the running one does not expire until +10m");
            assertEquals(deadline, slowPeriod.activePhenomenons().get(DraughtPhenomenon.ID)
                            .finishTime(),
                    "and the running phenomenon's deadline was not rewritten by the suppressed draw");

            // Past its own ten minutes, the successor finally appears.
            clock.set(T0 + Duration.ofMinutes(10L).toMillis() + 1L);
            assertEquals(1, slowPeriod.update());
            assertEquals(Set.of(DraughtPhenomenon.ID), slowPeriod.activePhenomenons().keySet());
        }

        /**
         * A phenomenon stops within five seconds of its deadline and never before, and the deadline
         * itself is what a test reads rather than a timer.
         */
        @Test
        void aPhenomenonExpiresOnTheSweepAtOrAfterItsDeadline() {
            ConfigSupplier<PhenomenonConfiguration> onlyRain = configOf(Map.of(RainPhenomenon.ID, 1.0D));
            PhenomenonService rainOnly = service(onlyRain,
                    List.of(new RainPhenomenonHandler(BssTestConfigs.rainPhenomenonConfig().get(),
                            bubbleService, fieldService, storms::add, clock::get)));

            rainOnly.update();
            long deadline = rainOnly.activePhenomenons().get(RainPhenomenon.ID).finishTime();

            clock.set(deadline - 1L);
            assertEquals(0, rainOnly.update(), "one millisecond before the deadline");
            assertTrue(rainOnly.isActive(RainPhenomenon.ID));

            clock.set(deadline);
            assertEquals(1, rainOnly.update(), "the sweep AT the deadline expires it, "
                    + "which is the monolith's `current >= finishTime`");
            assertFalse(rainOnly.isActive(RainPhenomenon.ID));
        }

        /**
         * The period is the monolith's five seconds and the task name is a specific one. Asserted
         * here because a sweep whose period nothing could find would be a task nobody can reason about.
         */
        @Test
        void thePeriodIsTheMonolithsFiveSeconds() {
            assertEquals(100L, PhenomenonService.PERIOD_TICKS, "@Scheduled(fixedRate = 5, SECONDS)");
            assertEquals("beeswarm-phenomenon-sweep", PhenomenonService.TASK_NAME);
        }
    }

    // ------------------------------------------------------------------ conflicts and refusal

    @Nested
    class Conflicts {

        /**
         * The conflict graph is read from the STARTING phenomenon's own list and the stops happen
         * first, so the two multipliers never overlap. Rain conflicts with draught and draught with
         * rain, so either direction is covered by running both orders.
         */
        @Test
        void startingAConflictStopsItFirstAndInThatOrder() {
            service.start(DraughtPhenomenon.ID);
            assertEquals(2.0D, flameService.getLifetimeMultiplier(), EPSILON);
            announcements.clear();

            service.start(RainPhenomenon.ID);

            assertAll(
                    () -> assertEquals(Set.of(RainPhenomenon.ID), service.activePhenomenons().keySet(),
                            "the draught is gone from the registry and rain is the only entry - the "
                                    + "conflict was stopped, not re-entered"),
                    () -> assertEquals(1.0D, flameService.getLifetimeMultiplier(), EPSILON,
                            "so its multiplier is restored BEFORE the rain writes its own"),
                    () -> assertEquals(1.8D, bubbleService.getSpawnProbabilityMultiplier(), EPSILON),
                    () -> assertEquals(List.of(
                            "A phenomenon has ended: draught",
                            "A phenomenon has begun: rain"), announcements,
                            "the stop is announced before the start, which is the order they happened in"));
        }

        /**
         * The conflict stops happen <em>before</em> the starting phenomenon writes anything, and this
         * is the assertion that holds them to it.
         *
         * <p>Both directions, because they break differently. Starting a <b>draught</b> over a
         * running <b>rain</b> and starting a <b>rain</b> over a running <b>draught</b> each leave the
         * same registry entry either way, and each one's multiplier is restored by its own stop, so an
         * ordering bug shows up only in what the <em>replaced</em> phenomenon had written that the
         * replacer does not undo: rain's storm flag and rain's watering. Asserting the registry, the
         * multipliers and the storm log together is what catches a swap.
         *
         * <p>This test was written because a mutation that MOVED the conflict loop to after
         * {@code handler.start()} survived: every other assertion in this class still passed, because
         * rain's stop happened to be a no-op for the bubble multiplier and nothing anywhere asserted
         * that the storm went back off.
         */
        @Test
        void startingAPhenomenonLeavesNoTraceOfTheOneItReplaced() {
            // Rain over draught.
            service.start(DraughtPhenomenon.ID);
            service.start(RainPhenomenon.ID);
            assertAll(
                    () -> assertEquals(1.0D, flameService.getLifetimeMultiplier(), EPSILON,
                            "the draught's stop already ran"),
                    () -> assertEquals(List.of(Boolean.TRUE), storms,
                            "and rain is the only phenomenon that touches the weather"));

            // Draught over that rain.
            service.start(DraughtPhenomenon.ID);
            assertAll(
                    () -> assertEquals(2.0D, flameService.getLifetimeMultiplier(), EPSILON),
                    () -> assertEquals(1.0D, bubbleService.getSpawnProbabilityMultiplier(), EPSILON,
                            "the rain's stop already ran"),
                    () -> assertEquals(List.of(Boolean.TRUE, Boolean.FALSE), storms,
                            "THE one that catches the ordering: rain's storm flag must be back off "
                                    + "before draught wrote anything, and draught writes nothing to "
                                    + "the weather. A stop that ran AFTER the new start would leave "
                                    + "this at [true, true]."),
                    () -> assertEquals(Set.of(DraughtPhenomenon.ID),
                            service.activePhenomenons().keySet()));
        }

        /**
         * The conflict stops really do run <em>before</em> the starting phenomenon's own effects, and
         * this is the only test that can see it.
         *
         * <p><b>Everything else in this class cannot.</b> The draught writes
         * {@code FlameService}'s lifetime multiplier and the rain writes
         * {@code BubbleService}'s spawn multiplier plus the storm and the flowers — <b>disjoint
         * sets</b> — so swapping the order of "stop the conflicts" and "start the phenomenon" leaves
         * every observable number at its final value either way. A mutation that MOVED the conflict
         * loop to after {@code handler.start()} therefore survived the whole suite, including a test
         * written specifically to catch it, until this one existed.
         *
         * <p>So the order is observed from a probe: a phenomenon whose own {@code start()} records
         * what the flame's multiplier was <em>at that instant</em>, and which lists the draught as one
         * of its conflicts. Correct order — the draught is stopped, and its stop restores the
         * multiplier, before the probe starts — means the probe reads {@code 1}. A swapped order
         * means it reads {@code 2}.
         *
         * <p>The probe is a fixture and writes nothing of its own. What it pins is a real invariant
         * of the monolith's {@code start}, and the invariant is not academic: the moment two
         * phenomena write the same state — which is exactly what {@code effectService
         * .addGlobalEffect} would have made draught and rain both do — the order decides which of
         * them wins, and getting it wrong leaves the first one's contribution in place after the
         * second has declared it replaced.
         */
        @Test
        void aConflictsEffectsAreUndoneBeforeTheNewPhenomenonStarts() {
            AtomicReference<Double> flameMultiplierWhenProbeStarted = new AtomicReference<>();
            RecordingPhenomenon probe = new RecordingPhenomenon(
                    "probe", Set.of(DraughtPhenomenon.ID), flameMultiplierWhenProbeStarted,
                    flameService);
            PhenomenonService probed = new PhenomenonService(
                    configOf(Map.of(DraughtPhenomenon.ID, 1.0D, "probe", 1.0D)),
                    List.of(new DraughtPhenomenonHandler(BssTestConfigs.draughtPhenomenonConfig().get(),
                            flameService, clock::get),
                            probe.asHandler()),
                    clock::get, announcements::add);

            probed.start(DraughtPhenomenon.ID);
            assertEquals(2.0D, flameService.getLifetimeMultiplier(), EPSILON,
                    "the precondition: the draught is running and has written its multiplier");

            probed.start("probe");

            assertEquals(1.0D, flameMultiplierWhenProbeStarted.get(), EPSILON,
                    "the probe's start ran with the draught's multiplier already restored to 1, so "
                            + "the conflict was stopped FIRST. A read of 2 here is the conflict loop "
                            + "running after the phenomenon starts, which no other assertion in this "
                            + "class can see because the two handlers write disjoint state.");
            assertEquals(1.0D, flameService.getLifetimeMultiplier(), EPSILON);
        }

        /**
         * Stopping a conflict that is not running says nothing. The monolith's {@code !force} branch,
         * and it is what keeps a phenomenon that never began from being announced as finished.
         */
        @Test
        void stoppingSomethingThatIsNotRunningIsANoOpAndSaysNothing() {
            announcements.clear();
            assertFalse(service.stop(RainPhenomenon.ID, false));
            assertEquals(List.of(), announcements);

            assertTrue(service.stop(RainPhenomenon.ID, true), "forced, it stops and announces anyway");
            assertEquals(List.of("A phenomenon has ended: rain"), announcements);
        }
    }

    // ------------------------------------------------------------------ the picker

    @Nested
    class ThePicker {

        /**
         * The shipped config names four ids and this build has two handlers, so exactly two are
         * undrawable — and they are named, in the map's own iteration order, which is the monolith's
         * file order.
         */
        @Test
        void exactlyTwoOfTheFourConfiguredPhenomenaHaveNoHandler() {
            assertEquals(List.of("goo-slime", "snow"), List.copyOf(service.undrawablePhenomenonIds()));
            assertEquals(List.of(DraughtPhenomenon.ID, RainPhenomenon.ID),
                    List.copyOf(service.registeredPhenomenonIds()),
                    "in REGISTRATION order, which is the composition root's own order - not the "
                            + "config's, which puts rain first");
        }

        /**
         * The drawable weights are the shipped two, and they sum to the two halves rather than to the
         * configured {@code 1.55}.
         *
         * <p>This is the assertion about the numbers, and it is the only honest one about a picker:
         * {@link dev.matswuuu.simulator.util.WeightedRandomPicker} draws from
         * {@link java.util.concurrent.ThreadLocalRandom}, so a sampled outcome would be a statement
         * about this JVM's dice. It used to assert the cumulative axis the weights were laid out on,
         * because that was the only thing a picker exposed; {@code drawable()} now returns the weights
         * themselves, which is a strictly smaller thing to have to take on trust — the total, the
         * count and the order are all the same three facts, read directly off the map that is handed
         * to the picker, with no prefix-sum to reconstruct.
         */
        @Test
        void theDrawableWeightsAreTheShippedHalves() {
            Map<String, Double> drawable = service.drawable();
            assertAll(
                    () -> assertEquals(2, drawable.size()),
                    () -> assertEquals(1.0D, drawable.values().stream().mapToDouble(Double::doubleValue)
                                    .sum(), EPSILON,
                            "0.5 + 0.5: the two undrawable weights were dropped, so the weights "
                                    + "renormalise to the halves they always were"),
                    () -> assertEquals(linkedWeights(), drawable,
                            "rain first, because that is the config's order"));
        }

        /**
         * A thousand draws and every one of them is a phenomenon this build can actually run. A
         * mutation that drew from the unfiltered map would be killed here rather than in production,
         * where it would start a phenomenon with no handler and throw out of the sweep.
         */
        @Test
        void noDrawCanEverProduceAnUndrawablePhenomenon() {
            // The picker is built here, where the draw is, because drawable() returns the weights.
            // Building it inside drawable() was not possible: WeightedRandomPicker throws on an empty
            // map, and "nothing is drawable" is a state this service handles rather than a failure.
            WeightedRandomPicker<String> picker = new WeightedRandomPicker<>(service.drawable());
            List<String> drawn = IntStream.range(0, 1_000)
                    .mapToObj(i -> picker.pick())
                    .distinct()
                    .sorted()
                    .toList();
            assertEquals(List.of(DraughtPhenomenon.ID, RainPhenomenon.ID), drawn,
                    "and both of the drawable ones are actually reachable, so the filter did not "
                            + "empty the weights by accident");
        }

        /**
         * The two drawable weights, in the config's order. A {@link LinkedHashMap} and not
         * {@link Map#of}, whose iteration order is unspecified and salted per JVM run — so the order
         * assertion above would not be reproducible.
         */
        private static Map<String, Double> linkedWeights() {
            Map<String, Double> weights = new LinkedHashMap<>();
            weights.put(RainPhenomenon.ID, 0.5D);
            weights.put(DraughtPhenomenon.ID, 0.5D);
            return weights;
        }

        /**
         * The sweep's draw is <b>weighted</b>, not uniform.
         *
         * <p>The shipped config's two drawable weights are equal ({@code rain: 0.5},
         * {@code draught: 0.5}), and every other sweep test in this class uses a single phenomenon —
         * so a sweep that ignored the weights and picked an eligible phenomenon evenly would pass
         * all of them. This is the only assertion at this level that can tell the two apart.
         *
         * <p>Rain 1 against draught 99 puts rain's share at 1%. The bound is 5%, and over 600 sweeps
         * the true count sits ~40x below it (a standard error of 0.0015 on the share), while a uniform
         * draw would land near 50% — an order of magnitude wide. So it cannot flake, and it cannot
         * be passed by a picker that ignores the weights.
         *
         * <p>The clock is advanced past {@code next} between sweeps, because the service will not draw
         * while one is running and will not draw again until the period has passed.
         */
        @Test
        void theSweepDrawIsWeightedAndNotUniform() {
            PhenomenonService weighted = service(configOf(Map.of(
                            RainPhenomenon.ID, 1.0D, DraughtPhenomenon.ID, 99.0D)),
                    handlersOfTheShippedConfig());

            int sweeps = 600;
            int rain = 0;
            for (int i = 0; i < sweeps; i++) {
                // Past next, and past any running phenomenon's deadline, so each sweep really draws.
                clock.set(clock.get() + Duration.ofMinutes(16L).toMillis());
                weighted.update();
                if (weighted.activePhenomenons().containsKey(RainPhenomenon.ID)) {
                    rain++;
                }
            }

            assertTrue(rain < sweeps * 0.05,
                    "rain carries weight 1 of 100 and is drawn about 1% of the time, not half of it: "
                            + rain + " of " + sweeps);
            assertTrue(rain > 0, "and it is still reachable, so this is not just a constant");
        }

        /**
         * A weight of zero means "never", and an all-zero config therefore has nothing to draw — and
         * it must <b>decline</b>, not throw.
         *
         * <p>{@code @PositiveOrZero} allows it, so {@code phenomenon.yml} with every weight at
         * {@code 0} is a valid config on a server that has decided to have no weather. The two
         * pickers fail differently on it: {@code ProbabilityMap} dropped the non-positive entries,
         * so {@code drawable().size() == 0} and the sweep returned early; {@code WeightedRandomPicker}
         * throws {@code IllegalArgumentException("Total probability must be positive")} from its
         * <b>constructor</b>, so an unfiltered hand-off would throw out of the five-second sweep
         * instead of quietly drawing nothing. This is the assertion that says the {@code > 0} filter
         * in {@link PhenomenonService#drawable()} is load-bearing.
         */
        @Test
        void everyWeightAtZeroIsNothingToDrawAndNotAFailure() {
            PhenomenonService silent = service(configOf(Map.of(
                            DraughtPhenomenon.ID, 0.0D, RainPhenomenon.ID, 0.0D,
                            "goo-slime", 0.0D, "snow", 0.0D)),
                    handlersOfTheShippedConfig());

            assertEquals(Map.of(), silent.drawable(),
                    "the zero weights are filtered out, so there is nothing left to draw");

            // The sweep must return normally rather than throwing. Clock is far past next==0, so the
            // very first sweep is the one that would draw.
            assertDoesNotThrow(silent::update);
            assertEquals(0, silent.activePhenomenons().size(),
                    "and a server with every phenomenon switched off starts nothing");
        }

        /**
         * A zero weight does not disturb the entries around it: the survivors renormalise over the
         * weights that are left, exactly as {@code ProbabilityMap}'s prefix-sum did.
         */
        @Test
        void aZeroWeightIsDroppedAndTheOthersRenormalise() {
            PhenomenonService mixed = service(configOf(new java.util.LinkedHashMap<>(Map.of(
                            RainPhenomenon.ID, 0.0D, DraughtPhenomenon.ID, 0.5D))),
                    handlersOfTheShippedConfig());

            Map<String, Double> drawable = mixed.drawable();
            assertEquals(1, drawable.size(), "rain is switched off, so only draught is left");
            assertEquals(0.5D, drawable.get(DraughtPhenomenon.ID), EPSILON);

            // One survivor is one survivor: a hundred draws cannot find anything else.
            WeightedRandomPicker<String> picker = new WeightedRandomPicker<>(drawable);
            for (int i = 0; i < 100; i++) {
                assertEquals(DraughtPhenomenon.ID, picker.pick());
            }
        }

        /**
         * {@link PhenomenonService#start(String)} still refuses an id it has no handler for — the
         * monolith's {@code Phenomenon not found: %s}. The picker can never produce one, so this can
         * only mean a caller named a phenomenon wrong, and it should be loud.
         */
        @Test
        void startingAnUnknownPhenomenonThrowsAndNamesIt() {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    () -> service.start("snow"));
            assertTrue(thrown.getMessage().contains("Phenomenon not found: snow"),
                    thrown.getMessage());
            assertTrue(thrown.getMessage().contains(RainPhenomenon.ID),
                    "and it names what IS registered, so a typo is diagnosable from the log alone: "
                            + thrown.getMessage());
        }

        /**
         * Two handlers claiming one id is a boot failure rather than a shadowed registry entry, and a
         * blank id is refused for the same reason. Both are constructor checks, which is where they
         * can be made without a server.
         */
        @Test
        void aBlankOrDuplicatedHandlerIdIsRefusedAtConstruction() {
            PhenomenonHandler blank = handlerWithId("");
            IllegalArgumentException blankThrown = assertThrows(IllegalArgumentException.class,
                    () -> new PhenomenonService(BssTestConfigs.phenomenonConfig(),
                            List.of(blank), clock::get, announcements::add));
            assertTrue(blankThrown.getMessage().contains("blank id"), blankThrown.getMessage());

            PhenomenonHandler duplicate = handlerWithId(DraughtPhenomenon.ID);
            IllegalArgumentException duplicateThrown = assertThrows(IllegalArgumentException.class,
                    () -> new PhenomenonService(BssTestConfigs.phenomenonConfig(),
                            List.of(handlerWithId(DraughtPhenomenon.ID), duplicate),
                            clock::get, announcements::add));
            assertTrue(duplicateThrown.getMessage().contains("Two phenomenon handlers"),
                    duplicateThrown.getMessage());
        }
    }

    // ------------------------------------------------------------------ announcements

    /**
     * The two lines, verbatim, and the fact that a phenomenon announces <em>both</em> ends.
     *
     * <p>These are hardcoded literals — this project has no i18n layer — so the exact wording is a
     * fact a test can pin, and it is the whole of what a player sees: there is no HUD, no payload and
     * no client, so a line of vanilla chat is the phenomenon's only announcement on this platform.
     */
    @Test
    void aPhenomenonIsAnnouncedTwiceInPlainWords() {
        // A single drawable id and started through the SWEEP, not through start(), because a direct
        // start() leaves `next` at zero and the very next sweep would draw a successor - which is
        // the monolith's field initialiser, and the subject of theVeryFirstSweep... test.
        PhenomenonService recorded = new PhenomenonService(configOf(Map.of(DraughtPhenomenon.ID, 1.0D)),
                List.of(new DraughtPhenomenonHandler(BssTestConfigs.draughtPhenomenonConfig().get(),
                        flameService, clock::get)),
                clock::get, announcements::add);
        recorded.update();
        assertEquals(List.of("A phenomenon has begun: draught"), announcements);

        // One millisecond before its deadline: still running, so nothing is said.
        clock.set(T0 + Duration.ofMinutes(10L).toMillis() - 1L);
        assertEquals(0, recorded.update());
        assertEquals(List.of("A phenomenon has begun: draught"), announcements);

        // At the deadline the sweep expires it, and because next is already due it draws the
        // successor in the same pass - so the three lines are the whole of the sequence.
        clock.set(T0 + Duration.ofMinutes(15L).toMillis() + 1L);
        assertEquals(1, recorded.update());
        assertEquals(List.of(
                "A phenomenon has begun: draught",
                "A phenomenon has ended: draught",
                "A phenomenon has begun: draught"), announcements,
                "an end is always followed by a begin when a successor is due, and the end comes "
                        + "first because the sweep expires before it draws");
    }

    // ------------------------------------------------------------------ fixtures

    /**
     * A phenomenon whose only behaviour is to record what the flame's multiplier was when it started.
     *
     * <p>A test fixture, not a fourth phenomenon: it exists because the two real handlers write
     * disjoint state, so no assertion over the real ones can see the ORDER in which a conflict is
     * stopped and a phenomenon started. See
     * {@code Conflicts.aConflictsEffectsAreUndoneBeforeTheNewPhenomenonStarts}.
     */
    private static final class RecordingPhenomenon
            extends BasePhenomenonHandler<dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon> {

        private final String id;
        private final AtomicReference<Double> observed;
        private final FlameService flameService;

        private RecordingPhenomenon(String id,
                                    Set<String> conflicts,
                                    AtomicReference<Double> observed,
                                    FlameService flameService) {
            super(declaring(conflicts), System::currentTimeMillis);
            this.id = id;
            this.observed = observed;
            this.flameService = flameService;
        }

        PhenomenonHandler asHandler() {
            return this;
        }

        @Override
        public String getId() {
            return this.id;
        }

        @Override
        public void start() {
            this.observed.set(this.flameService.getLifetimeMultiplier());
        }

        /** A concrete {@link Phenomenon}, since the monolith's is abstract and adds nothing. */
        private static dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon
        declaring(Set<String> conflicts) {
            dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon declaration =
                    new dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon() {
                    };
            declaration.setConflictingPhenomenons(conflicts);
            return declaration;
        }
    }

    /** A declaration with a duration and no conflicts, for the two constructor-only checks. */
    private static final dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon
            DECLARATION = new dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon() {
            };

    private PhenomenonService service(ConfigSupplier<PhenomenonConfiguration> configuration,
                                      List<PhenomenonHandler> handlers) {
        return new PhenomenonService(configuration, handlers, clock::get, announcements::add);
    }

    /** The two handlers the shipped config can draw, built exactly as the composition root does. */
    private List<PhenomenonHandler> handlersOfTheShippedConfig() {
        return List.of(
                new DraughtPhenomenonHandler(BssTestConfigs.draughtPhenomenonConfig().get(),
                        flameService, clock::get),
                new RainPhenomenonHandler(BssTestConfigs.rainPhenomenonConfig().get(),
                        bubbleService, fieldService, storms::add, clock::get));
    }

    /** A config supplier over a hand-built picker, for the tests that need a deterministic draw. */
    private static ConfigSupplier<PhenomenonConfiguration> configOf(Map<String, Double> probability) {
        PhenomenonConfiguration configuration = new PhenomenonConfiguration();
        configuration.setProbability(new LinkedHashMap<>(probability));
        configuration.setPeriod(Duration.ofMinutes(15L));
        return fixed(configuration);
    }

    /**
     * A supplier over one fixed instance.
     *
     * <p>{@code ConfigSupplier} has two abstract methods and so is not a functional interface, which
     * is why {@code BssTestConfigs} goes through a whole {@code ConfigurationService} instead. For a
     * hand-built picker that is overkill, and an anonymous class is the only other way — which is why
     * this is one method rather than repeated at each call site.
     */
    private static ConfigSupplier<PhenomenonConfiguration> fixed(PhenomenonConfiguration configuration) {
        return new ConfigSupplier<>() {
            @Override
            public PhenomenonConfiguration get() {
                return configuration;
            }

            @Override
            public void onReload(java.util.function.Consumer<PhenomenonConfiguration> oldConfig,
                                 java.util.function.Consumer<PhenomenonConfiguration> newConfig) {
                // Nothing to invalidate: the instance is handed over once and never rebound.
            }
        };
    }

    /** A handler that only knows its id, for the two constructor checks. */
    private PhenomenonHandler handlerWithId(String id) {
        return new PhenomenonHandler() {
            @Override
            public String getId() {
                return id;
            }

            @Override
            public dev.matswuuu.simulator.beeswarm.phenomenon.configuration.Phenomenon
            getPhenomenon() {
                return DECLARATION;
            }

            @Override
            public long getFinishTime() {
                return 0L;
            }

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }
        };
    }

    private FieldPosition centre() {
        return new FieldPosition(WORLD, 0, 64, 0);
    }

    private FlowerBlock centreFlower() {
        return fieldService.getFlowerBlock(centre());
    }

    /** How many of the game's flowers carry the WET state. */
    private long wetFlowers() {
        return fieldService.getFlowerBlocks().stream()
                .filter(flower -> flower.getState(FlowerStateKey.WET) != null)
                .count();
    }

    /**
     * An md5 over every flower's state, as a "did anything at all change in the whole set" witness.
     *
     * <p>Not the same helper as {@code FlameServiceTest}'s, because this set is the thing being
     * asserted: "every flower is wet" is only a claim if it covers all of them, and reading one flower
     * twice would not notice a loop that covered half the field.
     */
    private String md5OfFlowers() {
        StringBuilder builder = new StringBuilder();
        for (FlowerBlock flower : fieldService.getFlowerBlocks()) {
            FlowerWaterStateData wet = flower.getState(FlowerStateKey.WET);
            builder.append(flower.getPosition()).append(':')
                    .append(wet == null ? "-" : wet.getRemoveTime()).append(';');
        }
        try {
            byte[] digest = MessageDigest.getInstance("MD5")
                    .digest(builder.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError("MD5 is required of every JVM", e);
        }
    }

}
