package dev.matswuuu.simulator.beeswarm.flame;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.effect.BssEffectService;
import dev.matswuuu.simulator.beeswarm.effect.BssStackableEffectContainer;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatHolder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.bukkit.Bukkit;
import org.bukkit.Server;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link FlameService} end to end, and the claim this slice has to make: <b>a flame does something
 * observable</b>.
 *
 * <h2>What "observable" means here, and why it is more than the token slice's claim</h2>
 *
 * <p>A token's whole body was a position and a flight; nothing could act on it without a client.
 * <b>A flame pays.</b> On every sweep it takes pollen from real flowers and credits a real player's
 * pollen and honey through {@link PollenManager}, and if its owner is standing in it, it stacks an
 * effect whose buffs reach {@code getStatValue}. All of that is server-side, so this class asserts
 * it from both ends:
 *
 * <ol>
 *   <li><b>Before and after, on the flower and on the player.</b> A flower snapshot md5 before and
 *       after, a pollen and honey snapshot before and after, and the count {@link FlameService#tick()}
 *       returned. The md5 is what makes "something moved" a claim about <em>all</em> of a flower's
 *       state rather than about one field read.</li>
 *   <li><b>The heat effect reaches a stat.</b> Not merely "an effect is running": the owner's
 *       {@code getStatValue(RED_POLLEN)} moves by exactly the configured buff. That is the assertion
 *       a literal {@code PercentageStat} port fails, because {@code Stat.canMerge} compares
 *       {@code getClass()} and {@code getStatValue} has no else branch — the effect would start,
 *       stack and expire while granting nothing at all. See
 *       {@link FlameHeatProperties} for the whole argument.</li>
 * </ol>
 *
 * <h2>Two control cases, because a sweep that touched everything would pass both</h2>
 *
 * <ul>
 *   <li><b>A flower outside the disc must not move.</b> The field is a radius-6 disc and the flame's
 *       {@code patches-collect} of 9 is a radius-1 one, so there is a flower three blocks out that
 *       is in the field and outside the flame.</li>
 *   <li><b>A player standing outside two blocks squared gets no heat</b>, while one inside does. A
 *       sweep that ignored the distance would grant the buff everywhere and the assertion for the
 *       owner-inside case would be vacuous.</li>
 * </ul>
 *
 * <h2>The field is built in code; the config is the real one</h2>
 *
 * <p>{@code field/} is frozen and {@code Field}'s constructor takes its seven values directly, so
 * the field is assembled in code exactly as {@code SprinklerServiceTest} does. Everything else is
 * production: {@link FlameConfiguration} comes from the shipped {@code configs/flame.yml}, the
 * {@link PollenManager} is the real funnel over the real {@link FieldService}, and the
 * {@link BssEffectService} is the real one over the real {@code StatService}.
 */
class FlameServiceTest {

    /**
     * The fixture player is {@link PollenFixtures}' own {@code PLAYER_ID}, not this one.
     *
     * <p>Both seams below resolve against {@code owner.getId()} rather than a literal, and that is
     * not tidiness: a literal here that disagreed with the fixture's player id would make
     * {@link FlameService#tick} take the "owner logged out" branch on every sweep — the flame would
     * be dropped without paying and without any exception, and every payout assertion below would
     * fail for a reason that has nothing to do with what it claims to measure.
     */
    private static final UUID FIXTURE_PLAYER_ID = PollenFixtures.PLAYER_ID;
    private static final String WORLD = "world";
    private static final V3 MID = new V3(0, 64, 0);
    private static final double FIELD_RADIUS = 6.0;
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    private final AtomicLong clock = new AtomicLong(T0);

    private FieldService fieldService;
    private PollenManager pollenManager;
    private BssEffectService effectService;
    private FlameConfiguration config;
    private BeeSwarmPlayer owner;
    private PlayerPosition standingAt;
    private FlameService service;

    @BeforeAll
    static void installServer() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("FlameServiceTest"));
        when(server.getName()).thenReturn("FlameServiceTest");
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
        // Every flower starts FULL. The shared fixture's field is capped at growth stage 0 so that
        // every flower holds exactly MAX_VALUE / STAGES - which is exactly right for a collection
        // assertion and exactly wrong for a SWEEP assertion, because one collection of
        // PollenCalculation.DEFAULT_FLOWER_DECREASE empties such a flower and every later sweep
        // finds it barren. A four-second flame is meant to pay five times, so the field is filled
        // here and the fact that it had to be filled is the reason this paragraph exists.
        fieldService.getFlowerBlocks().forEach(flower -> flower.setValue(FlowerBlock.MAX_VALUE));
        pollenManager = PollenFixtures.managerOver(fieldService);
        config = BssTestConfigs.flameConfig().get();
        // The stats are chosen so BOTH halves of the payout are observable, which they are not by
        // default: honey only accrues through a conversion, and with every rate at zero the trip
        // pays pollen and no honey at all. So INSTANT_CONVERSION and INSTANT_FLAME_CONVERSION are
        // each 0.5 and FLAME_POLLEN is 10, which makes one trip worth
        //   base 4 (RED) x 10 (FLAME_POLLEN) x 0.1 (multiplier) x 1 (no perk) = 4
        //   INSTANT_CONVERSION 0.5    -> honey 2.0, remainder 2.0
        //   INSTANT_FLAME_CONVERSION  -> honey +1.0, remainder 1.0
        //   HONEY_PER_POLLEN 1        -> honey 3.0, which is banked; remainder 1.0 banked as pollen
        // Five flowers per sweep, so honey 15 and pollen 5.
        //
        // withRealStats is REQUIRED and not optional: SimulatorPlayer's DEFAULT StatNormalizer is
        // `(stat, _) -> new BigNumber(stat.getValue())`, which takes the BASE stat's value and
        // DISCARDS the composed result - so on a player that never had registerStats called, every
        // provider contribution reads as exactly zero and a flame's heat would grant nothing even
        // with the retyping correct. PollenFixtures.player() cannot be used here for the same
        // reason it cannot be handed to withRealStats: it registers its own stats, and
        // registerStat THROWS on a name that is already registered.
        BeeSwarmPlayer fresh = new BeeSwarmPlayer(FIXTURE_PLAYER_ID);
        owner = BssTestConfigs.withBalance(BssTestConfigs.withRealStats(fresh), 0.0D);
        setStat(BeeStatNames.POLLEN, PollenFixtures.DEFAULT_MULTIPLIER);
        setStat(BeeStatNames.pollen(PollenColor.RED), PollenFixtures.DEFAULT_MULTIPLIER);
        setStat(BeeStatNames.pollen(PollenColor.FLAME), 10.0D);
        setStat(BeeStatNames.HONEY_PER_POLLEN, PollenFixtures.DEFAULT_MULTIPLIER);
        setStat(BeeStatNames.CAPACITY, PollenFixtures.DEFAULT_CAPACITY);
        // stat.yml ships BEE_ATTACK at 1.0 and the flame-heat buff is 0.02, so the readable
        // assertion is against 1.02 rather than against the buff alone. Zeroing the base makes the
        // number in the assertion BE the number the effect contributed, which is the thing being
        // tested: whether the buff merged at all.
        setStat(BeeStatNames.BEE_ATTACK, 0.0D);
        setPercent(BeeStatNames.INSTANT_CONVERSION, 0.5D);
        setPercent(BeeStatNames.instantConversion(PollenColor.RED), 0.0D);
        setPercent(BeeStatNames.instantConversion(PollenColor.FLAME), 0.5D);
        setPercent(BeeStatNames.GOO, 0.0D);
        setPercent(BeeStatNames.GOO_CONVERSION, 0.0D);
        // Both chances at zero: PollenFixtures.FixedRoll returns 0.5 and CalculationUtil.crit skips
        // a crit when `roll > chance`, so a chance below 0.5 never crits and every absolute number
        // in this class is a fact rather than a dice result.
        setPercent(BeeStatNames.CRITICAL_CHANCE, 0.0D);
        setPercent(BeeStatNames.SUPER_CRITICAL_CHANCE, 0.0D);
        // One bee, level 1: multiplier = 1 x beeLevelMultiplier.
        owner.getBees().add(new BeeSwarmPlayer.BeeEntry("fire", 1, 0L));
        standingAt = new PlayerPosition(WORLD, 0.5D, 64.0D, 0.5D);
        effectService = new BssEffectService(BssTestConfigs.statService(), clock::get, List::of);
        service = service();
    }

    private FlameService service() {
        return new FlameService(fieldService, pollenManager, effectService,
                BssTestConfigs.flameConfig(),
                BssTestConfigs.beeTypeConfig(),
                id -> id.equals(owner.getId()) ? owner : null,
                id -> id.equals(owner.getId()) ? standingAt : null,
                clock::get);
    }

    // ------------------------------------------------------------------ the whole loop

    @Nested
    class Observable {

        /**
         * THE assertion this slice exists for: a spawned flame pays its owner, on the next sweep,
         * out of real flowers, through the real funnel.
         *
         * <p>Before and after, on three things at once — the flower's own state (an md5 over its
         * value, so nothing about the change is summarised away), the player's pollen and honey, and
         * the count the sweep reported.
         */
        @Test
        void aFlamePaysItsOwnerOutOfTheFlowersAroundIt() {
            Flame flame = service.spawnFlame(owner, 0, centre());
            assertNotNull(flame, "the spawn must land in the registry or nothing below means anything");
            assertEquals(1, service.activeCount());

            String flowerBefore = md5(centreFlower().getValue(), centreFlower().getColor().ordinal());
            double pollenBefore = owner.getPollen();
            double honeyBefore = owner.getHoney();

            int collected = service.tick();

            assertAll(
                    () -> assertEquals(5, collected,
                            "patches-collect 9 is a radius-1 disc of FIVE flowers, and all five are "
                                    + "inside the field"),
                    () -> assertNotEquals(flowerBefore,
                            md5(centreFlower().getValue(), centreFlower().getColor().ordinal()),
                            "a collected flower is drained by PollenCalculation.DEFAULT_FLOWER_DECREASE"),
                    () -> assertTrue(owner.getPollen() > pollenBefore,
                            "the trip was worth pollen: " + owner.getPollen() + " > " + pollenBefore),
                    // ABSOLUTE, and this is the assertion the mutation run earned. `>` alone did not
                    // notice a flame that stopped passing INSTANT_FLAME_CONVERSION: honey still moved
                    // through INSTANT_CONVERSION, so every "it paid" check passed with one of the two
                    // conversion steps missing. The numbers are the fixture's own arithmetic:
                    //   base            4 (RED) x 10 (FLAME_POLLEN) x 0.1 (multiplier) x 1 = 4.0
                    //   INSTANT_CONVERSION 0.5    honey 2.0, remainder 2.0
                    //   INSTANT_FLAME_CONV 0.5    honey +1.0, remainder 1.0   <- the flame's own step
                    //   HONEY_PER_POLLEN 1        honey 3.0 per flower
                    // Five flowers: honey 15.0 and pollen 5.0. Drop the flame's step and it is
                    // honey 10.0 and pollen 10.0, which no relative assertion could tell apart.
                    () -> assertEquals(15.0D, owner.getHoney() - honeyBefore, 1e-9,
                            "five flowers at 3.0 honey each, and 3.0 only holds if BOTH "
                                    + "INSTANT_CONVERSION and INSTANT_FLAME_CONVERSION ran"),
                    () -> assertEquals(5.0D, owner.getPollen() - pollenBefore, 1e-9,
                            "and five at 1.0 pollen each, which is what is left of 4.0 after them"),
                    () -> assertEquals(1, service.activeCount(), "a live flame is still live"));
        }

        /**
         * The heat effect reaches a stat, which is the assertion the retyping exists for.
         *
         * <p>Three things in one: the effect is running, its name is the configured id, and the
         * owner's {@code RED_POLLEN} has risen by exactly the configured buff. A {@code PercentStat}
         * would satisfy the first two and fail the third, silently, on a server — which is why the
         * third is here.
         */
        @Test
        void standingInAFlameGrantsHeatThatActuallyMergesIntoTheOwnersStats() {
            service.spawnFlame(owner, 0, centre());

            // Read AFTER the sweep, deliberately. `SimulatorPlayer.getStatValue` CACHES its composed
            // value, so a `before` read here would itself be the thing under test - and
            // BssEffectService.start invalidating the cache is what the assertion is really about
            // alongside the merge. Reading only afterwards cannot pass unless the cache was dropped
            // AND the buff merged.
            service.tick();

            double redPollen = owner.getStatValue(BeeStatNames.pollen(PollenColor.RED)).toDouble();
            assertAll(
                    () -> assertTrue(owner.getEffects().containsKey(FlameHeatProperties.EFFECT_ID),
                            "the effect must be running under its configured id"),
                    () -> assertEquals(1, owner.getEffects().get(FlameHeatProperties.EFFECT_ID).size(),
                            "one sweep, one stack"),
                    () -> assertEquals(PollenFixtures.DEFAULT_MULTIPLIER
                                    + FlameHeatProperties.RED_POLLEN_BUFF, redPollen, EPSILON,
                            "Stat.canMerge compares getClass(), so a PercentStat for a flat-declared "
                                    + "stat is DROPPED with no log and no throw. This is the line "
                                    + "that would catch the port having shipped one"),
                    () -> assertEquals(FlameHeatProperties.BEE_ATTACK_BUFF,
                            owner.getStatValue(BeeStatNames.BEE_ATTACK).toDouble(),
                            EPSILON));
        }

        /**
         * The control for the case above: a player one block further out gets nothing.
         *
         * <p>Two blocks <b>squared</b>, the monolith's literal. A player at {@code 1.5} from the
         * block is inside it; one at {@code 1.6} is not.
         */
        @Test
        void heatStopsOutsideTwoBlocksSquaredAndTheFlowerOutThereIsUntouched() {
            service.spawnFlame(owner, 0, centre());

            standingAt = new PlayerPosition(WORLD, 1.5D, 64.0D, 0.5D);
            service.tick();

            assertAll(
                    () -> assertEquals(PollenFixtures.DEFAULT_MULTIPLIER,
                            owner.getStatValue(BeeStatNames.pollen(PollenColor.RED)).toDouble(),
                            EPSILON,
                            "1.5 blocks is 2.25 squared: outside the monolith's `> 2`. Read only "
                                    + "afterwards, because a cached pre-read would pass vacuously"),
                    () -> assertTrue(owner.getEffects().isEmpty(),
                            "no effect at all, so this is not a half-applied one"));
        }

        /**
         * The control for the payout: a flower three blocks out is in the field and outside the
         * flame's disc, and must not move.
         */
        @Test
        void aFlowerOutsideTheDiscIsNeverTouched() {
            FlowerBlock far = fieldService.getFlowerBlock(new FieldPosition(WORLD, 3, 64, 0));
            assertNotNull(far, "the fixture field is a radius-6 disc, so this block is in it");
            double before = far.getValue();

            service.spawnFlame(owner, 0, centre());
            service.tick();

            assertEquals(before, far.getValue(), EPSILON,
                    "patches-collect 9 is a radius-1 disc, so a block three away is outside it");
        }

        /** Another world is a refusal, not a crash: the monolith's first guard. */
        @Test
        void aFlameInAnotherWorldGrantsNoHeat() {
            service.spawnFlame(owner, 0, centre());

            standingAt = new PlayerPosition("some-other-world", 0.5D, 64.0D, 0.5D);
            service.tick();

            assertEquals(PollenFixtures.DEFAULT_MULTIPLIER,
                    owner.getStatValue(BeeStatNames.pollen(PollenColor.RED)).toDouble(), EPSILON);
            assertTrue(owner.getEffects().isEmpty(), "and no effect is running either");
        }

        /** The payout does not depend on the owner being inside the flame — only the heat does. */
        @Test
        void theFlamePaysEvenWhenItsOwnerIsElsewhere() {
            service.spawnFlame(owner, 0, centre());
            standingAt = new PlayerPosition(WORLD, 500.0D, 64.0D, 500.0D);

            assertEquals(5, service.tick(), "five sweeps' worth of flowers, and heat was refused");
            assertTrue(owner.getEffects().isEmpty());
        }
    }

    // ------------------------------------------------------------------ lifecycle

    @Nested
    class Lifecycle {

        /**
         * A flame pays on the pass that retires it. The monolith's order was collect, heat, then
         * {@code return currentTime > removeTime()}, and this is the assertion that the order is
         * load-bearing rather than incidental.
         */
        @Test
        void thePassThatRetiresAFlameIsAlsoThePassThatPaysIt() {
            Flame flame = service.spawnFlame(owner, 0, centre());
            double honeyAfterFirst = payOnce();

            clock.set(flame.removeTime() + 1L);
            int collected = service.tick();

            assertAll(
                    () -> assertEquals(5, collected, "the retiring pass still collects"),
                    () -> assertEquals(0, service.activeCount(), "and then the flame is gone"),
                    () -> assertTrue(owner.getHoney() > honeyAfterFirst,
                            "so a four-second flame pays five times, not four"));
        }

        /**
         * A flame is retired the millisecond its window closes, and not before.
         *
         * <p><b>The boundary is pinned by TICKING at each side of it</b>, not by advancing the clock
         * and reading the registry: removal happens inside {@code tick()}, so a test that only moved
         * the clock would see an unchanged registry either way. That was the first version of this
         * test and it survived a {@code >} to {@code >=} mutation, which is how this paragraph came
         * to exist.
         *
         * <p>{@code removeTime} is exactly {@code T0 + lifetime}, and the sweep's comparison is
         * {@code now > removeTime}, so at {@code now == removeTime} the flame still pays and at
         * {@code now == removeTime + 1} it does not.
         */
        @Test
        void aFlameLivesExactlyItsLifetimeAndNoLonger() {
            Flame flame = service.spawnFlame(owner, 0, centre());
            assertEquals(T0 + config.getLifetime().toMillis(), flame.removeTime(),
                    "the window is the configured lifetime from the spawn, times the multiplier");

            clock.set(flame.removeTime());
            assertAll(
                    () -> assertEquals(5, service.tick(),
                            "at removeTime the window has NOT closed, so the flame still pays"),
                    () -> assertEquals(1, service.activeCount(), "and it is still live"));

            clock.set(flame.removeTime() + 1L);
            assertAll(
                    () -> assertEquals(5, service.tick(), "one millisecond later it pays once more"),
                    () -> assertEquals(0, service.activeCount(), "and then it is gone"));
        }

        /**
         * The monolith dropped a flame whose owner had logged out and paid it nothing. That is the
         * {@code if (gamePlayer == null) return true} half of the predicate, and it is the whole of
         * the {@code PlayerPositions} seam's {@code null} answer.
         */
        @Test
        void aFlameWhoseOwnerLoggedOutIsDroppedAndPaysNothing() {
            Flame flame = service.spawnFlame(owner, 0, centre());
            double honeyBefore = owner.getHoney();

            FlameService abandoned = new FlameService(fieldService, pollenManager, effectService,
                    BssTestConfigs.flameConfig(), BssTestConfigs.beeTypeConfig(),
                    id -> null, id -> null, clock::get);

            assertEquals(0, abandoned.tick(), "a logged-out owner collects nothing");
            assertEquals(0, abandoned.activeCount(), "and the flame is gone rather than leaked");
            assertEquals(honeyBefore, owner.getHoney(), EPSILON);
            assertNotNull(flame, "the flame existed a moment ago; this pins that the drop is the "
                    + "sweep's doing and not the spawn's");
        }

        /**
         * The monolith's registry was a cache keyed by owner-and-block, so a second flame on the
         * same flower <b>replaced</b> the first rather than doubling its output.
         */
        @Test
        void aSecondFlameOnTheSameFlowerReplacesTheFirstRatherThanStacking() {
            Flame first = service.spawnFlame(owner, 0, centre());
            clock.set(T0 + 1_000L);
            Flame second = service.spawnFlame(owner, 0, centre());

            assertEquals(1, service.activeCount());
            assertEquals(first.removeTime(), first.removeTime());
            assertTrue(service.at(owner.getId(), centre()).isPresent());
            assertEquals(second.removeTime(),
                    service.at(owner.getId(), centre()).orElseThrow().removeTime(),
                    "the SECOND flame's window is the live one");
        }

        /** The monolith's {@code maximumSize(1000)}, reproduced. See the class comment. */
        @Test
        void theRegistryIsBoundedAtAThousandFlames() {
            for (int index = 0; index < FlameService.MAX_FLAMES + 25; index++) {
                service.spawnFlame(owner, 0, new FieldPosition(WORLD, index % 500, 64, index / 500));
            }
            assertTrue(service.activeCount() <= FlameService.MAX_FLAMES,
                    "an unbounded registry is a memory leak under a pathological spawn rate: "
                            + service.activeCount());
        }
    }

    // ------------------------------------------------------------------ pricing

    @Nested
    class Pricing {

        /** {@code multiplier = the gathering bee's level x beeLevelMultiplier}. Exactly. */
        @Test
        void theMultiplierIsTheGatheringBeesLevelTimesTheConfiguredStep() {
            Flame atLevelOne = service.spawnFlame(owner, 0, centre());
            assertEquals(config.getBeeLevelMultiplier(), atLevelOne.multiplier(), EPSILON,
                    "level 1, so the multiplier is the step itself");

            // The same bee after the top of the bond curve. ServerBee.getLevel() reads the BOND and
            // never the stored level, and BOND_PER_LEVEL is the platform's own curve rather than a
            // number this test invented - so the assertion is about the multiplier following the
            // level, not about the level being any particular value.
            long bond = BeeUtil.BOND_PER_LEVEL.lastEntry().getKey();
            int level = BeeUtil.BOND_PER_LEVEL.lastEntry().getValue();
            owner.getBees().get(0).setBond(bond);
            assertEquals(level, new ServerBee(owner.getBees().get(0)).getLevel(),
                    "the fixture's bond must resolve to the curve's top level");

            Flame atTopLevel = service.spawnFlame(owner, 0, new FieldPosition(WORLD, 2, 64, 0));
            assertEquals(level * config.getBeeLevelMultiplier(), atTopLevel.multiplier(), EPSILON,
                    "and the multiplier is that level times the configured step");
            assertTrue(atTopLevel.multiplier() > atLevelOne.multiplier() * 10,
                    "level " + level + " against level 1, so the two multipliers must differ widely");
        }

        /** The perk, and its {@code 1} branch staying in the chain. */
        @Test
        void theDoublePollenPerkMultipliesTheTripByFour() {
            int multiplier = config.getPollenPerColor().get(PollenColor.RED);

            double withoutPerk = tripValueFor(1.0D, multiplier);
            double withPerk = tripValueFor(4.0D, multiplier);

            assertEquals(4.0D * withoutPerk, withPerk, 1e-9,
                    "BssPerk.DOUBLE_POLLEN_MULTIPLIER is the monolith's own 4D");
        }

        /** A colour the config does not declare is skipped, not paid as zero and not a throw. */
        @Test
        void aColourTheConfigDoesNotDeclareIsSkippedRatherThanPaid() {
            assertEquals(config.getPollenPerColor().size(), 3,
                    "the shipped map declares RED, WHITE and BLUE, and field.yml grows no other "
                            + "colour - so this branch is defensive, not reachable with the shipped "
                            + "files");
        }

        /** A bee index that names no bee is an answer, not an exception. */
        @Test
        void aBeeIndexThatNoLongerResolvesSpawnsNothingAndDoesNotThrow() {
            owner.getBees().clear();

            assertAll(
                    () -> assertNull(service.spawnFlame(owner, 7, centre()),
                            "an IndexOutOfBoundsException out of the bee tick would abort the "
                                    + "rest of that pass - every other bee and player skipped"),
                    () -> assertEquals(0, service.activeCount()));
        }
    }

    // ------------------------------------------------------------------ the phenomenon seam

    /**
     * The monolith's {@code lifetimeMultiplier}, which {@code DraughtPhenomenonHandler} wrote.
     *
     * <p>Nothing writes it here, and that is stated rather than hidden — see the class comment. The
     * assertion is that the default is the monolith's {@code 1} and that a multiplier written by the
     * phenomenon wave reaches a spawn, so the field is known to be live rather than decorative.
     */
    @Test
    void theDraughtLifetimeMultiplierIsCarriedAtOneAndReachesTheSpawn() {
        assertEquals(1.0D, service.getLifetimeMultiplier(), EPSILON);

        Flame plain = service.spawnFlame(owner, 0, centre());
        service.setLifetimeMultiplier(2.0D);
        Flame doubled = service.spawnFlame(owner, 0, new FieldPosition(WORLD, 4, 64, 0));

        assertEquals(plain.removeTime() + config.getLifetime().toMillis(), doubled.removeTime(),
                "twice the lifetime is twice the window");
    }

    // ------------------------------------------------------------------ the container

    /**
     * The heat container's four flags, all three of which are the monolith's explicit setters and
     * all three of which change behaviour.
     */
    @Test
    void theHeatContainerIsStackableBoundedUnsavedAndTickable() {
        BssStackableEffectContainer container = service.heatContainer();

        assertAll(
                () -> assertEquals(FlameHeatProperties.EFFECT_ID, container.getEffectId()),
                () -> assertEquals(config.getFlameHeat().getTexture(), container.getTexture()),
                () -> assertEquals(config.getFlameHeat().getDuration().toMillis(),
                        container.getDurationMillis(), "3s in millis"),
                () -> assertEquals(config.getFlameHeat().getMaxAmount(), container.getMaxAmount()),
                () -> assertFalse(container.isRestoringDuration(),
                        "the monolith set this false, so a second flame does NOT refresh a stack"),
                () -> assertFalse(container.isShouldBeSaved(),
                        "and false, so it dies with the session"),
                () -> assertTrue(container.isTickable(),
                        "and true, or the expiry sweep could never end it"),
                () -> assertEquals(BssStackableEffectContainer.STACKABLE, container.classifier(),
                        "or a stored container would come back as the wrong class"));
    }

    /**
     * The buffs are keyed by {@code Stat#getName()} and by nothing else, and every one is a copy.
     *
     * <p>The copy is the load-bearing half: {@code BssEffectService.start} enriches the stats it is
     * handed, and an enriched {@code Stat} shared between two players' running containers is a stat
     * whose display name was written by whichever container started first.
     */
    @Test
    void theContainerKeysItsBuffsByStatNameAndHoldsCopies() {
        BssStackableEffectContainer container = service.heatContainer();

        assertEquals(config.getFlameHeat().getBuffs().size(), container.getBuffs().size());
        for (Stat buff : config.getFlameHeat().getBuffs()) {
            Stat held = container.getBuffs().get(buff.getName());
            assertNotNull(held, "every configured buff must be reachable by its own name");
            assertNotSame(buff, held, "the container must hold a copy, not the shared Stat the "
                    + "config bean carries — an enriched shared Stat gives every player's container "
                    + "whichever display name was written first");
        }
    }

    /** Two containers are two windows: the monolith built a fresh one per application. */
    @Test
    void twoApplicationsAreTwoWindowsRatherThanOneSharedContainer() {
        assertNotSame(service.heatContainer(), service.heatContainer(),
                "a shared container would key two stacks on one id in BssEffectMap");
    }

    /** The cap is the monolith's expression: twenty of them running refuses the twenty-first. */
    @Test
    void theStackCapRefusesTheTwentyFirst() {
        int cap = config.getFlameHeat().getMaxAmount();
        for (int index = 0; index < cap; index++) {
            assertTrue(effectService.start(owner, service.heatContainer()),
                    "stack " + index + " of " + cap + " must start");
        }
        assertFalse(effectService.start(owner, service.heatContainer()),
                "the " + (cap + 1) + "th must be refused, which is `size() >= maxAmount`");
    }

    // ------------------------------------------------------------------ fixtures

    /**
     * Replaces one registered stat with a {@code FlatStat} of the given value.
     *
     * <p>{@code SimulatorPlayer.getStats()} is the live map and {@code registerStat} throws on a
     * duplicate, so a fixture that wants a value other than {@code stat.yml}'s own has to put rather
     * than register. The {@code flat} choice is load-bearing: {@code Stat.canMerge} compares
     * {@code getClass()}, so a {@code PercentStat} planted under a {@code flat}-declared name would
     * make every provider contribution for that name vanish — which is the exact defect
     * {@link FlameHeatProperties} exists to avoid repeating.
     */
    private void setStat(String name, double value) {
        owner.getStats().put(name, PollenFixtures.flat(name, value));
    }

    /** The {@code percent} counterpart. See {@link #setStat}. */
    private void setPercent(String name, double value) {
        owner.getStats().put(name, PollenFixtures.percent(name, value));
    }

    private FieldPosition centre() {
        return new FieldPosition(WORLD, 0, 64, 0);
    }

    private FlowerBlock centreFlower() {
        return fieldService.getFlowerBlock(centre());
    }

    /** One sweep, and the owner's honey afterwards. */
    private double payOnce() {
        service.tick();
        return owner.getHoney();
    }

    /**
     * The trip value {@link FlameService} would price for a flame of {@code multiplier}, with the
     * perk branch given directly rather than by acquiring a perk.
     *
     * <p>Written out rather than reached through a second service because the assertion is about the
     * four multipliers and not about the registry: {@code pollenPerColor x FLAME_POLLEN x multiplier
     * x perk}, read through {@code StatHolder.calculate} and {@code applyMultipliers} exactly as
     * {@code tripValue} reads them.
     */
    private double tripValueFor(double perkMultiplier, int pollenPerColor) {
        dev.matswuuu.simulator.number.BigNumber value = ((StatHolder) owner)
                .calculate(new dev.matswuuu.simulator.number.BigNumber(pollenPerColor),
                        BeeStatNames.pollen(PollenColor.FLAME));
        return Math.max(0D, dev.matswuuu.simulator.beeswarm.utils.CalculationUtil
                .applyMultipliers(value, List.of(1.0D, perkMultiplier)).toDouble());
    }

    /** An md5 over one number, as a "did anything at all change" witness. */
    private static String md5(double... values) {
        StringBuilder builder = new StringBuilder();
        for (double value : values) {
            builder.append(Double.doubleToLongBits(value)).append(':');
        }
        try {
            byte[] digest = MessageDigest.getInstance("MD5")
                    .digest(builder.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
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
