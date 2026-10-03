package dev.matswuuu.simulator.beeswarm.bubble;

import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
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
import dev.matswuuu.simulator.beeswarm.user.PollenFixtures;
import dev.matswuuu.simulator.beeswarm.user.PollenManager;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.beeswarm.util.PlayerPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link BubbleService} end to end, and the four ways a bubble is not a flame.
 *
 * <h2>The four differences, each with its own assertion</h2>
 *
 * <ol>
 *   <li><b>It is popped by its owner walking onto it</b>, once, and then it is gone. Every other
 *       assertion in {@link #popping()} is a control for this one.</li>
 *   <li><b>Its registry is a {@code Set}, not a keyed cache</b>, so a second bubble for the same
 *       owner and block with a different multiplier STACKS beside the first rather than replacing
 *       it. That is the monolith's asymmetry and {@link #theRegistryStacksWhereAFlameWouldReplace()}
 *       holds it down.</li>
 *   <li><b>It tests expiry BEFORE the pop</b>, so a bubble that outlived its window pays nothing at
 *       all — where a flame pays on the pass that retires it. {@link #anExpiredBubblePaysNothing()}
 *       is the assertion, and it is the sharpest difference between the two subsystems.</li>
 *   <li><b>Its disc is seventeen blocks against a flame's five</b>, because {@code 29} is not a
 *       square. {@link PatchUtilTest} derives that arithmetic and this class checks the field is
 *       wide enough for it to be observable at all.</li>
 * </ol>
 *
 * <h2>What is observable</h2>
 *
 * <p>Same claim as the flame's, and it is a real one: the pop pays through the real
 * {@link PollenManager} into a real player's pollen and honey, and the sweep's returned count plus
 * a before/after on both the flower and the player is what says so. The {@link WorldFlowers} seam is
 * answered by a table rather than by Bukkit — see its own class comment for why that is a seam and
 * not a shortcut — and one test deliberately answers {@code false} for everything, which is the
 * {@code !fieldService.isFlower(block)} half of the monolith's condition.
 */
class BubbleServiceTest {

    private static final UUID FIXTURE_PLAYER_ID = PollenFixtures.PLAYER_ID;
    private static final String WORLD = "world";
    private static final V3 MID = new V3(0, 64, 0);
    private static final double FIELD_RADIUS = 6.0;
    private static final double EPSILON = 1e-9;
    private static final long T0 = 1_700_000_000_000L;

    private final AtomicLong clock = new AtomicLong(T0);

    private FieldService fieldService;
    private PollenManager pollenManager;
    private BubbleConfiguration config;
    private BeeSwarmPlayer owner;
    private PlayerPosition standingAt;
    private BubbleService service;

    @BeforeAll
    static void installServer() {
        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BubbleServiceTest"));
        when(server.getName()).thenReturn("test");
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
        // A bubble's own version of the flame fixture's fill: the shared field is capped at stage 0
        // so each flower holds exactly one decrease's worth, which is right for a single collection
        // and wrong for anything that sweeps.
        fieldService.getFlowerBlocks().forEach(flower -> flower.setValue(FlowerBlock.MAX_VALUE));
        pollenManager = PollenFixtures.managerOver(fieldService);
        config = BssTestConfigs.bubbleConfig().get();

        BeeSwarmPlayer fresh = new BeeSwarmPlayer(FIXTURE_PLAYER_ID);
        owner = BssTestConfigs.withBalance(BssTestConfigs.withRealStats(fresh), 0.0D);
        owner.getBees().add(new BeeSwarmPlayer.BeeEntry("bubble", 1, 0L));
        // withRealStats is required for the same reason it is in FlameServiceTest: SimulatorPlayer's
        // default StatNormalizer DISCARDS the composed value, so every provider contribution reads
        // zero without it. Nothing here reads an effect, but the funnel reads six stats and the
        // normalizer also clamps, so a player without one is a different player.
        put(BeeStatNames.POLLEN, PollenFixtures.DEFAULT_MULTIPLIER);
        put(BeeStatNames.pollen(PollenColor.RED), PollenFixtures.DEFAULT_MULTIPLIER);
        put(BeeStatNames.pollen(PollenColor.BUBBLE), 40.0D);
        put(BeeStatNames.HONEY_PER_POLLEN, PollenFixtures.DEFAULT_MULTIPLIER);
        put(BeeStatNames.CAPACITY, PollenFixtures.DEFAULT_CAPACITY);
        // Both conversion steps at a quarter, so BOTH the trip's own step and the base one are
        // load-bearing in the absolute numbers below and neither can be dropped without moving them:
        //   base            4 (RED) x 40 (BUBBLE_POLLEN) x 0.05 (beeLevelMultiplier) x 1 = 8.0
        //   INSTANT_CONVERSION   0.25  honey 2.0, remainder 6.0
        //   INSTANT_BUBBLE_CONV   0.25  honey +1.5 = 3.5, remainder 4.5   <- the bubble's own step
        // Seventeen flowers: honey 59.5 and pollen 76.5. Drop the bubble's step and it is honey 34.0
        // and pollen 102.0 - both different, and neither is reachable by "it paid something".
        putPercent(BeeStatNames.INSTANT_CONVERSION, 0.25D);
        putPercent(BeeStatNames.instantConversion(PollenColor.RED), 0.0D);
        putPercent(BeeStatNames.instantConversion(PollenColor.BUBBLE), 0.25D);
        putPercent(BeeStatNames.GOO, 0.0D);
        putPercent(BeeStatNames.GOO_CONVERSION, 0.0D);
        putPercent(BeeStatNames.CRITICAL_CHANCE, 0.0D);
        putPercent(BeeStatNames.SUPER_CRITICAL_CHANCE, 0.0D);

        standingAt = new PlayerPosition(WORLD, 0.5D, 64.0D, 0.5D);
        service = service((world, x, y, z) -> true);
    }

    /** A service whose world answers everything, or nothing, as the test asks. */
    private BubbleService service(WorldFlowers worldFlowers) {
        return new BubbleService(fieldService, pollenManager, BssTestConfigs.bubbleConfig(),
                worldFlowers,
                id -> id.equals(owner.getId()) ? owner : null,
                id -> id.equals(owner.getId()) ? standingAt : null,
                clock::get);
    }

    // ------------------------------------------------------------------ the pop

    @Nested
    class Popping {

        /**
         * THE assertion: a bubble pays its owner, once, over the seventeen blocks its disc covers,
         * through the real funnel — and then leaves the world.
         */
        @Test
        void aPoppedBubblePaysItsOwnerOverItsWholeDiscAndThenLeaves() {
            Bubble bubble = service.spawnBubble(owner, 0, centre());
            assertNotNull(bubble);
            assertEquals(1, service.activeCount());

            double pollenBefore = owner.getPollen();
            double honeyBefore = owner.getHoney();
            double flowerBefore = centreFlower().getValue();

            int collected = service.tick();

            assertAll(
                    () -> assertEquals(17, collected,
                            "patches-collect 29 is a radius-2 disc of thirteen plus the four axis "
                                    + "neighbours at three - and all seventeen are in a radius-6 field"),
                    () -> assertTrue(centreFlower().getValue() < flowerBefore,
                            "the centre flower was drained"),
                    () -> assertTrue(owner.getPollen() > pollenBefore,
                            "the pop was worth pollen"),
                    // ABSOLUTE for the same reason the flame's is: a `>` would not notice the
                    // bubble's own conversion step going missing, because INSTANT_CONVERSION alone
                    // still produces honey. See the fixture's comment for the arithmetic.
                    () -> assertEquals(59.5D, owner.getHoney() - honeyBefore, 1e-9,
                            "seventeen flowers at 3.5 honey each, and 3.5 only holds if BOTH "
                                    + "INSTANT_CONVERSION and INSTANT_BUBBLE_CONVERSION ran"),
                    () -> assertEquals(76.5D, owner.getPollen() - pollenBefore, 1e-9,
                            "and seventeen at 4.5 pollen each, which is what is left of 8.0"),
                    () -> assertEquals(0, service.activeCount(),
                            "a bubble is one-shot: popped means gone"),
                    () -> assertFalse(service.isActive(bubble)));
        }

        /** Two blocks squared, the monolith's literal, both ways. */
        @Test
        void theOwnerHasToBeInsideTwoBlocksSquared() {
            service.spawnBubble(owner, 0, centre());
            standingAt = new PlayerPosition(WORLD, 1.5D, 64.0D, 0.5D);
            assertEquals(0, service.tick(), "2.25 squared is outside");
            assertEquals(1, service.activeCount(), "and the bubble waits");

            standingAt = new PlayerPosition(WORLD, 1.0D, 64.0D, 0.5D);
            assertEquals(17, service.tick(), "1.0 squared is inside, and it is still waiting to pop");
            assertEquals(0, service.activeCount());
        }

        /** The other world guard: a refusal, and specifically a DROP rather than a wait. */
        @Test
        void aBubbleInAnotherWorldIsDroppedRatherThanLeftWaiting() {
            service.spawnBubble(owner, 0, centre());

            standingAt = new PlayerPosition("some-other-world", 0.5D, 64.0D, 0.5D);
            assertEquals(0, service.tick(), "no flower pays, because the owner is elsewhere");
            assertEquals(0, service.activeCount(),
                    "the monolith returned true for a world mismatch, so the bubble left the world");
        }

        /** A logged-out owner drops it and pays nothing, as a flame's does. */
        @Test
        void aBubbleWhoseOwnerLoggedOutIsDropped() {
            service.spawnBubble(owner, 0, centre());
            BubbleService gone = new BubbleService(fieldService, pollenManager,
                    BssTestConfigs.bubbleConfig(), (world, x, y, z) -> true,
                    id -> null, id -> null, clock::get);

            assertEquals(0, gone.tick());
            assertEquals(0, gone.activeCount());
            assertEquals(1, service.activeCount(),
                    "and the original service is untouched: the drop belongs to the sweep that saw "
                            + "null, and every service owns its own registry");
        }

        /**
         * The sharpest difference from a flame: <b>an expired bubble pays nothing.</b>
         *
         * <p>The monolith's expression was {@code currentTime > bubble.removeTime() ||
         * popBubble(...)}, and {@code ||} short-circuits — so the expiry test runs first and a
         * bubble that outlived its window never reached the pop. A flame collects <em>before</em>
         * its own expiry test and so pays five times over four seconds; a bubble pays four or pays
         * nothing at all.
         */
        @Test
        void anExpiredBubblePaysNothingAtAll() {
            Bubble bubble = service.spawnBubble(owner, 0, centre());
            double honeyBefore = owner.getHoney();

            clock.set(bubble.removeTime() + 1L);

            assertAll(
                    () -> assertEquals(0, service.tick(), "expiry is tested before the pop"),
                    () -> assertEquals(0, service.activeCount()),
                    () -> assertEquals(honeyBefore, owner.getHoney(), EPSILON,
                            "not one drop of honey, unlike a flame's final sweep"));
        }

        /** Not yet expired: it still pops. The boundary is {@code >}, not {@code >=}. */
        @Test
        void aBubbleAtItsRemoveTimeStillPops() {
            Bubble bubble = service.spawnBubble(owner, 0, centre());
            clock.set(bubble.removeTime());

            assertEquals(17, service.tick(), "the window has not closed yet");
            assertEquals(0, service.activeCount());
        }

        /**
         * The {@code !fieldService.isFlower(block)} half of the monolith's condition, which is the
         * reason this class takes a {@link WorldFlowers} seam at all.
         *
         * <p>Every block here IS in the field's map and the world says none of them is a flower
         * any more — the case a world edit under a boot-time map produces.
         */
        @Test
        void aBlockTheWorldNoLongerHoldsIsSkippedEvenThoughTheFieldMapStillDoes() {
            BubbleService edited = service((world, x, y, z) -> false);
            edited.spawnBubble(owner, 0, centre());
            double honeyBefore = owner.getHoney();

            assertEquals(0, edited.tick(), "seventeen blocks, none of them a flower any more");
            assertEquals(honeyBefore, owner.getHoney(), EPSILON);
            assertEquals(0, edited.activeCount(), "and the bubble still popped: nothing to pay");
        }

        /** A field block with no pollen in it is skipped by {@code PollenManager}'s own refusal. */
        @Test
        void anEmptiedFlowerPaysNothing() {
            fieldService.getFlowerBlocks().forEach(flower -> flower.setValue(0.0D));
            service.spawnBubble(owner, 0, centre());
            double honeyBefore = owner.getHoney();

            assertEquals(0, service.tick(), "every flower is barren");
            assertEquals(honeyBefore, owner.getHoney(), EPSILON);
        }
    }

    // ------------------------------------------------------------------ registry

    @Nested
    class Registry {

        /**
         * The asymmetry with the flame, which is the monolith's and not a tidying opportunity.
         *
         * <p>A flame's registry was a {@code Cache} keyed by owner-and-block, so a second flame on
         * the same flower replaced the first. A bubble's was {@code Set<Bubble>.add} and
         * {@code Bubble} is a record, so two bubbles for the same owner and block with the
         * <em>same</em> multiplier are equal and the second is dropped — while two with different
         * multipliers are both live.
         */
        @Test
        void theRegistryStacksWhereAFlameWouldReplace() {
            Bubble first = service.spawnBubble(owner, 0, centre());
            assertEquals(1, service.activeCount());

            // The SAME bubble again: a record's equals says these are one bubble, and the set says so.
            assertEquals(first, service.spawnBubble(owner, 0, centre()));
            assertEquals(1, service.activeCount(), "an equal bubble is the same bubble");

            // A different multiplier: the bee's bond raised, so the level and the multiplier moved.
            owner.getBees().get(0).setBond(BeeUtil.BOND_PER_LEVEL.lastEntry().getKey());
            Bubble second = service.spawnBubble(owner, 0, centre());
            assertFalse(first.multiplier() == second.multiplier(),
                    "the two must differ or this test is not about the registry");
            assertEquals(2, service.activeCount(), "and both are live");
            assertEquals(2, service.ownedBy(owner.getId()).size());
            assertTrue(service.anyOf(owner.getId()).isPresent());
        }

        /** A bee index that names no bee is an answer, not an exception. */
        @Test
        void aBeeIndexThatNoLongerResolvesSpawnsNothingAndDoesNotThrow() {
            owner.getBees().clear();

            assertAll(
                    () -> assertNull(service.spawnBubble(owner, 3, centre())),
                    () -> assertEquals(0, service.activeCount()));
        }
    }

    // ------------------------------------------------------------------ pricing

    @Nested
    class Pricing {

        /** {@code multiplier = level x beeLevelMultiplier}, plus the gift term, which is inert. */
        @Test
        void theMultiplierIsTheGatheringBeesLevelTimesTheConfiguredStep() {
            Bubble atLevelOne = service.spawnBubble(owner, 0, centre());
            assertEquals(config.getBeeLevelMultiplier(), atLevelOne.multiplier(), EPSILON);

            long bond = BeeUtil.BOND_PER_LEVEL.lastEntry().getKey();
            int level = BeeUtil.BOND_PER_LEVEL.lastEntry().getValue();
            owner.getBees().get(0).setBond(bond);
            assertEquals(level, new ServerBee(owner.getBees().get(0)).getLevel());

            Bubble atTopLevel = service.spawnBubble(owner, 0, new FieldPosition(WORLD, 5, 64, 0));
            assertEquals(level * config.getBeeLevelMultiplier(), atTopLevel.multiplier(), EPSILON);
        }

        /**
         * The gift term is carried and read, and applied to nothing.
         *
         * <p>{@code ServerBee.isGifted()} is a constant {@code false} because {@code BeeEntry} is a
         * frozen document element with no {@code gifted} field, so the multiplier above is the level
         * term alone and the configured {@code giftedBlueBeeMultiplier} never enters it. That is a
         * gap with a named owner, not a decision — and the number is asserted so a future port that
         * silently started halving it would fail here.
         */
        @Test
        void theGiftTermIsCarriedAndInertAndThatIsStated() {
            assertEquals(0.15D, config.getGiftedBlueBeeMultiplier(), EPSILON,
                    "the monolith's value, carried in the file and the bean");
            assertFalse(new ServerBee(owner.getBees().get(0)).isGifted(),
                    "and nothing can set it yet, so it never reaches a multiplier");
        }
    }

    // ------------------------------------------------------------------ probability and the phenomenon

    /** The rain multiplier, defaulted to 1 and written by nothing here. See the class comment. */
    @Test
    void theRainSpawnProbabilityMultiplierIsCarriedAtOneAndReachesTheRoll() {
        assertEquals(0.25D, service.getGatherSpawnProbability(), EPSILON, "0.25 x 1");
        service.setSpawnProbabilityMultiplier(4.0D);
        assertEquals(1.0D, service.getGatherSpawnProbability(), EPSILON,
                "and the monolith multiplied rather than added, so a rain of 4 makes it certain");
    }

    // ------------------------------------------------------------------ fixtures

    private FieldPosition centre() {
        return new FieldPosition(WORLD, 0, 64, 0);
    }

    private FlowerBlock centreFlower() {
        return fieldService.getFlowerBlock(centre());
    }

    private void put(String name, double value) {
        owner.getStats().put(name, PollenFixtures.flat(name, value));
    }

    private void putPercent(String name, double value) {
        owner.getStats().put(name, PollenFixtures.percent(name, value));
    }

}
