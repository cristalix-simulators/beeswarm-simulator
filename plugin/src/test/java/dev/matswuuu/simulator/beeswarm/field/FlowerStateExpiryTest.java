package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.item.special.BssGooService;
import dev.matswuuu.simulator.beeswarm.stat.PollenColor;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.beeswarm.field.sprinkler.SprinklerService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The state-removal sweep: a temporary flower state stops being true when its deadline passes.
 *
 * <p>This class exists because of a <b>live defect</b>, not a missing feature. Nothing in the tree
 * consulted {@link FlowerStateData#getRemoveTime()}, so a flower that had ever been watered kept
 * {@link FlowerWaterStateData#INCREASE_BOOST}'s 3 000 ms off its regrowth period for the rest of its
 * life — 10 000 ms became 7 000 ms and stayed there. Since
 * {@link dev.matswuuu.simulator.beeswarm.phenomenon.PhenomenonService}'s {@code next} starts at zero
 * (the monolith's own value), the first phenomenon is due five seconds after boot, and
 * {@link dev.matswuuu.simulator.beeswarm.phenomenon.natural.RainPhenomenonHandler} waters
 * <em>every flower in the game</em> for its whole duration. So the first rain left every flower
 * regrowing about 43% more often, permanently.
 *
 * <p><b>No existing test could see it</b>, because every one of them drove a single cycle: a flower
 * was made wet, its period was read, and nothing asked the question the defect lives in — which is
 * what the period is a fortnight later. The first test below is that question.
 *
 * <h2>Every deadline here is the producer's, never this class's</h2>
 *
 * <p>The producers disagree, and deliberately: the sprinkler writes
 * {@link SprinklerService#WATER_DURATION_MILLIS} (2 000, the monolith's
 * {@code water(block, 2_000)}), a rain writes the phenomenon's whole declared duration, and
 * {@link BssGooService} writes its own {@code GOO_DURATION_MILLIS} (4 000, the monolith's gumdrop
 * figure). A sweep carrying a per-key duration table would have to be handed all three and could
 * quietly give one branch another's; a sweep that reads each state's own deadline is told once, by
 * the producer that owns it. {@link #gooKeepsItsOwnFourSecondsAndDoesNotInheritTheWetTwo()} is the
 * assertion that says so.
 */
class FlowerStateExpiryTest {

    /** A stamp no state below is written against, so nothing expires by accident. */
    private static final long T0 = 1_000_000L;

    /** A flower with a field, a world and a value, built the way production builds one. */
    private static FlowerBlock flower() {
        return new FlowerBlock("sunflower", new FieldPosition("apiary", 0, 64, 0),
                PollenColor.WHITE, 10.0);
    }

    // ---------------------------------------------------------------- the round trip

    /**
     * The defect, as a test: <b>wet regrows sooner → the state is dropped → it regrows normally
     * again.</b>
     *
     * <p>Three assertions in one order, and each is load-bearing. The first says the boost is real
     * (without it the test would pass on a build where WET does nothing). The second says the sweep
     * drops the state at its own deadline. The third is the one that could not be asserted before
     * this sweep existed: the period is back to {@link FlowerBlock#INCREASE_PERIOD}, so a flower is
     * no longer permanently 43% faster.
     *
     * <p>Arithmetic rather than a sampled observation, because the whole claim is about two numbers
     * 3 000 apart and nothing about randomness.
     */
    @Test
    void wetRegrowsSoonerAndTheSweepPutsTheNormalPeriodBack() {
        FlowerBlock flower = flower();

        assertEquals(FlowerBlock.INCREASE_PERIOD, flower.getNextIncrease(),
                "a fresh flower has never been watered, so it is at the full period");

        // The rain's half: what RainPhenomenonHandler.start() does to every flower in the game.
        flower.setState(new FlowerWaterStateData(T0 + 5_000L));

        assertTrue(flower.containsState(FlowerStateKey.WET));
        assertEquals(FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                flower.getNextIncrease(),
                "a wet flower regrows sooner: 10 000 ms becomes 7 000 ms, which is 43% more often and "
                        + "is the whole of what rain does to a flower");

        // One millisecond early: nothing is spent.
        assertEquals(0, flower.removeExpiredStates(T0 + 5_000L - 1));
        assertEquals(FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                flower.getNextIncrease(),
                "a state is spent AT its deadline, not one millisecond before it - the monolith's "
                        + "`System.currentTimeMillis() >= removeTime`, verbatim");

        // At the deadline: gone, and the period is back.
        assertEquals(1, flower.removeExpiredStates(T0 + 5_000L));
        assertFalse(flower.containsState(FlowerStateKey.WET),
                "this is the assertion that could not be made before the sweep existed: without it a "
                        + "wet flower's boost was permanent, and the first rain made every flower in "
                        + "the game regrow 43% more often for good");
        assertNull(flower.getState(FlowerStateKey.WET));
        assertEquals(FlowerBlock.INCREASE_PERIOD, flower.getNextIncrease(),
                "and the flower's regrowth period is the monolith's INCREASE_PERIOD again");
    }

    /**
     * The same round trip across a whole field rather than one hand-built flower, because the defect
     * was never local to a flower — rain waters <em>every</em> flower in the game.
     */
    @Test
    void theBoostAndItsRemovalCoverEveryFlowerInTheField() {
        FieldService service = new FieldService(TestWorldIds.NAMED, List.of(
                new Field("sunflower", 0, 0, FieldColor.WHITE, Map.of(PollenColor.WHITE, 100.0),
                        new FieldArea("apiary", new V3(0, 64, 0), 2, 0))));
        assertEquals(13, service.getFlowerBlocks().size(), "a radius-2 disc at height 0");

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            flower.setState(new FlowerWaterStateData(T0 + 1_000L));
        }
        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertEquals(FlowerBlock.INCREASE_PERIOD - FlowerWaterStateData.INCREASE_BOOST,
                    flower.getNextIncrease(), "every one of them is wet");
        }

        assertEquals(0, service.removeExpiredStates(T0 + 999L), "one millisecond early: none of them");
        assertEquals(13, service.removeExpiredStates(T0 + 1_000L), "at the deadline: all thirteen");

        for (FlowerBlock flower : service.getFlowerBlocks()) {
            assertFalse(flower.containsState(FlowerStateKey.WET));
            assertEquals(FlowerBlock.INCREASE_PERIOD, flower.getNextIncrease(),
                    "and every one of them is back to the normal period");
        }
        assertEquals(0, service.removeExpiredStates(Long.MAX_VALUE),
                "and a second sweep has nothing left to do, which is what a scheduled task does "
                        + "fifty-nine times out of sixty on a quiet server");
    }

    // ---------------------------------------------------------------- the GOO branch's own duration

    /**
     * GOO is <b>not</b> WET, and this is the assertion that keeps the two apart.
     *
     * <p>{@link BssGooService} is a frozen package and its state constructor is private, so the only
     * way to make a goo state is {@code setGoo} and the only way to learn its deadline is to read it
     * back off the state. That is what this does — the producer's own number, never a constant
     * duplicated here — so a change to {@code GOO_DURATION_MILLIS} cannot leave this test asserting
     * a fiction.
     *
     * <p>The shape is the trap this closes. A sweep with a per-key duration table — "WET lasts 2 000,
     * and goo is also a state, so goo lasts 2 000" — would drop the goo at {@code now + 2 000},
     * silently halving its life. So this asserts the goo is still goo one tick past the WET deadline
     * and gone at its own.
     */
    @Test
    void gooKeepsItsOwnFourSecondsAndDoesNotInheritTheWetTwo() {
        FlowerBlock flower = flower();

        long before = System.currentTimeMillis();
        BssGooService.BssGooState goo = BssGooService.setGoo(flower);
        long after = System.currentTimeMillis();
        long deadline = goo.getRemoveTime();

        assertTrue(deadline >= before + BssGooService.GOO_DURATION_MILLIS
                        && deadline <= after + BssGooService.GOO_DURATION_MILLIS,
                "the goo state's deadline is now + its own four seconds, the monolith's "
                        + "GooService.gumdrop(..., 4_000, ...) figure, measured here rather than "
                        + "recomputed: " + deadline + " against " + before + " and " + after);
        assertTrue(BssGooService.GOO_DURATION_MILLIS > SprinklerService.WATER_DURATION_MILLIS,
                "and the point of the test: GOO's duration is LONGER than WET's, so a sweep that "
                        + "used one duration for both would cut goo short");

        long pastTheWetDeadline = deadline - BssGooService.GOO_DURATION_MILLIS
                + SprinklerService.WATER_DURATION_MILLIS + 1;
        assertTrue(pastTheWetDeadline < deadline,
                "the probe point really is before this state's own deadline, or the next assertion "
                        + "would pass for the wrong reason");

        assertEquals(0, flower.removeExpiredStates(pastTheWetDeadline),
                "a tick past the two seconds a WET state lasts, the goo is untouched - this is the "
                        + "assertion a shared-duration sweep fails");
        assertTrue(BssGooService.isGoo(flower));

        assertEquals(1, flower.removeExpiredStates(deadline),
                "and it is gone exactly when its own four seconds are up");
        assertFalse(BssGooService.isGoo(flower));
    }

    /**
     * Three states, three deadlines, one flower — the sweep judges each on its own.
     *
     * <p>EnumMap iterates in key-ordinal order ({@code GOO}, then {@code WET}, then {@code ICE}), so
     * a sweep that removed through an iterator over the live map would hit a
     * {@code ConcurrentModificationException} on its first removal. This is the regression that
     * catches it, and it is why {@link FlowerBlock#removeExpiredStates(long)} walks a copy.
     */
    @Test
    void eachStateIsJudgedOnItsOwnDeadlineInTheSamePass() {
        FlowerBlock flower = flower();
        flower.setState(new StandInState(FlowerStateKey.GOO, T0 + 4_000L));
        flower.setState(new FlowerWaterStateData(T0 + 1_000L));
        flower.setState(new StandInState(FlowerStateKey.ICE, T0 + 9_000L));

        assertEquals(0, flower.removeExpiredStates(T0));
        assertEquals(0, flower.removeExpiredStates(T0 + 999L));
        assertEquals(1, flower.removeExpiredStates(T0 + 1_000L),
                "only WET is spent at its own deadline");
        assertFalse(flower.containsState(FlowerStateKey.WET));
        assertTrue(flower.containsState(FlowerStateKey.ICE));
        assertTrue(flower.containsState(FlowerStateKey.GOO));

        assertEquals(1, flower.removeExpiredStates(T0 + 4_000L), "then GOO at four seconds");
        assertEquals(1, flower.removeExpiredStates(T0 + 9_000L), "then ICE at nine");
        assertFalse(flower.containsState(FlowerStateKey.ICE));
        assertEquals(0, flower.removeExpiredStates(Long.MAX_VALUE), "and nothing is left over");
    }

    // ---------------------------------------------------------------- removeState

    @Test
    void removeStateDropsOneKeyAndReportsWhetherThereWasOne() {
        FlowerBlock flower = flower();
        flower.setState(new StandInState(FlowerStateKey.GOO, T0));
        flower.setState(new FlowerWaterStateData(T0));

        assertTrue(flower.removeState(FlowerStateKey.GOO), "there was one to drop");
        assertFalse(flower.containsState(FlowerStateKey.GOO));
        assertTrue(flower.containsState(FlowerStateKey.WET), "and dropping one key leaves the others");

        assertFalse(flower.removeState(FlowerStateKey.GOO),
                "a second removal reports that nothing was there, so a caller can count without "
                        + "re-reading the map");
        assertFalse(flower.removeState(null), "a null key is 'no state', not a throw");
        assertTrue(flower.containsState(FlowerStateKey.WET), "and changed nothing either");
    }

    @Test
    void aFreshFlowerHasNothingToExpireAndSaysZero() {
        FlowerBlock flower = flower();

        for (FlowerStateKey key : FlowerStateKey.values()) {
            assertFalse(flower.containsState(key));
        }
        assertEquals(0, flower.removeExpiredStates(Long.MAX_VALUE),
                "no states, no work - and the empty-map short circuit is what keeps the sweep off "
                        + "the allocation path for the thousands of flowers nothing has ever "
                        + "touched");
    }

    @Test
    void aStateWithADeadlineOfZeroIsSpentImmediately() {
        // removeTime is a plain long and nothing stops a producer writing 0. The monolith's
        // isExpired() said yes to that too; there was no guard here to remove.
        FlowerBlock flower = flower();
        flower.setState(new StandInState(FlowerStateKey.GOO, 0L));

        assertEquals(1, flower.removeExpiredStates(0L));
        assertFalse(flower.containsState(FlowerStateKey.GOO));
    }

    @Test
    void theExpiryComparisonIsAtTheDeadlineNotAfterIt() {
        FlowerStateData state = new StandInState(FlowerStateKey.GOO, T0);

        assertFalse(state.isExpired(T0 - 1));
        assertTrue(state.isExpired(T0), "the monolith's `currentTimeMillis() >= removeTime`");
        assertTrue(state.isExpired(T0 + 1));
        assertSame(FlowerStateKey.GOO, state.getStateKey());
    }

    /**
     * A state with no producer in this slice, so the ICE and GOO branches can be given deadlines
     * without depending on the freeze ability's private constructor.
     */
    private static final class StandInState extends FlowerStateData {

        private final FlowerStateKey key;

        StandInState(FlowerStateKey key, long removeTime) {
            super(removeTime);
            this.key = key;
        }

        @Override
        public FlowerStateKey getStateKey() {
            return this.key;
        }

    }

}