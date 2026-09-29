package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static dev.matswuuu.simulator.beeswarm.bee.controller.TestBees.assertStrictlyOnSegment;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Movement, arrival and the pollen-block predicate.
 *
 * <p>No Bukkit type appears here. That is by design: the only two things the chain needs from the
 * world are {@link BeeEntityController#getPlayerPosition} and
 * {@link BeeEntityController#isPollen}, both abstract and both stubbed by
 * {@link TestBees.StubController}. Do not add a Bukkit dependency to satisfy a test — see
 * {@code AGENTS.md}; {@code ru.cristalix.core:bukkit-api} on the test classpath breaks the Jackson
 * tests with a {@code NoClassFieldError}.
 */
class BeeEntityControllerTest {

    private static final double EPSILON = 1e-9;
    private static final double CELL_SIZE = 5.0;
    private static final UUID PLAYER = new UUID(0, 0);

    @BeforeEach
    void pinTheSwarmClock() {
        // TimeRandomUtils is a 3-second wall-clock bucket, not a random picker. Pin it so the
        // "which cell" assertions below are exact instead of flaky.
        TestBees.pinClock();
    }

    @AfterEach
    void releaseTheSwarmClock() {
        TestBees.releaseClock();
    }

    // ---------------------------------------------------------------- swarm fallback

    @Test
    void withNoHandlerTheBeeTakesItsIndexedSwarmCellAndLevelsOut() {
        TestBees.StubController controller = new TestBees.StubController();
        controller.playerPosition = new V3(1000, 0, -2000);
        var bee = new TestBees.StubBee(new V3(1000, 0, -2000));
        bee.pitch = 42F;

        controller.move(PLAYER, 0, bee, 1.0F);

        assertEquals(0F, bee.pitch, "the swarm fallback levels the bee out");
        // Cell 0 of the recorded order is (-5, 0, -5), offset by the player. The bee steps a
        // fraction of the way there, so it lands strictly inside the segment and never on it.
        assertStrictlyOnSegment(new V3(1000, 0, -2000), new V3(995, 0, -2005), bee.getPosition());
    }

    @Test
    void eachBeeIndexPicksADifferentCell() {
        TestBees.StubController controller = new TestBees.StubController();
        var first = new TestBees.StubBee(new V3(0, 0, 0));
        var second = new TestBees.StubBee(new V3(0, 0, 0));

        controller.move(PLAYER, 0, first, 1.0F);
        controller.move(PLAYER, 1, second, 1.0F);

        assertNotEquals(first.getPosition().getX(), second.getPosition().getX(),
                "beeIndex 0 and beeIndex 1 must not share a cell");
    }

    /**
     * {@code move} mutates a <em>copy</em> of the chosen cell. If it did not, the controller's own
     * {@code positions} list would drift towards the player every tick and the whole swarm would
     * eventually walk away from the origin.
     */
    @Test
    void theControllersOwnAreaIsNeverMutated() {
        TestBees.StubController controller = new TestBees.StubController();
        controller.playerPosition = new V3(500, 0, 500);
        var bee = new TestBees.StubBee(new V3(500, 0, 500));

        for (int i = 0; i < 100; i++) {
            controller.move(PLAYER, i, bee, 1.0F);
        }

        assertEquals(100, controller.positions.size());
        for (V3 cell : controller.positions) {
            assertEquals(0.0, cell.getY(), "cells are flat: " + cell);
            assertTrue(Math.abs(cell.getX()) <= CELL_SIZE, "x drifted: " + cell);
            assertTrue(Math.abs(cell.getZ()) <= CELL_SIZE, "z drifted: " + cell);
        }
    }

    // ---------------------------------------------------------------- interpolation

    /**
     * {@code move} steps toward the target, then interpolates between the new and previous
     * positions by {@code partialTicks}. At {@code 1.0} the interpolation is a no-op, so this pins
     * the raw step: {@code (target - position).normalize() * (speed + 0.5)}.
     *
     * <p>Note the {@code + 1} in {@link V3#length()}: for a delta of 4 the divisor is 5, not 4, so
     * a bee at speed {@code 0.04} moves {@code 4/5 * 0.54 == 0.432} on a 4-block delta. That
     * softening is why a bee never overshoots and converges asymptotically. It is frozen in
     * {@code V3}; do not compensate for it here.
     */
    @Test
    void aFullStepMovesByTheNormalisedDeltaTimesSpeedPlusHalf() {
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.registerHandler(claimingHandler(new V3(4, 0, 0)));

        controller.move(PLAYER, 0, bee, 1.0F);

        assertEquals(4.0 / 5.0 * (0.04 + 0.5), bee.getPosition().getX(), EPSILON);
        assertEquals(0.0, bee.getPosition().getY(), EPSILON);
        assertEquals(0.0, bee.getPosition().getZ(), EPSILON);
    }

    @Test
    void halfAPartialTickLandsHalfwayBetweenThePreviousAndTheStep() {
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.registerHandler(claimingHandler(new V3(4, 0, 0)));

        controller.move(PLAYER, 0, bee, 0.5F);

        double step = 4.0 / 5.0 * (0.04 + 0.5);
        assertEquals(step / 2.0, bee.getPosition().getX(), EPSILON);
    }

    @Test
    void aZeroLengthDeltaLeavesTheBeeWhereItIsInsteadOfProducingNaN() {
        // V3.length() returns sqrt(...) + 1 precisely so that normalize() on a zero vector is a
        // no-op rather than 0/0. Pinned here because V3Test only covers the arithmetic, not the
        // consequence for a bee — and a NaN position would silently poison the whole swarm.
        TestBees.StubController controller = new TestBees.StubController();
        controller.registerHandler(claimingHandler(new V3(3, 3, 3)));
        var bee = new TestBees.StubBee(new V3(3, 3, 3));

        controller.move(PLAYER, 0, bee, 1.0F);

        assertEquals(3.0, bee.getPosition().getX(), EPSILON);
        assertEquals(3.0, bee.getPosition().getY(), EPSILON);
        assertEquals(3.0, bee.getPosition().getZ(), EPSILON);
    }

    @Test
    void previousPositionIsThePositionBeforeTheStep() {
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.registerHandler(claimingHandler(new V3(4, 0, 0)));

        controller.move(PLAYER, 0, bee, 1.0F);

        assertEquals(0.0, bee.getPrevPosition().getX(), EPSILON);
        assertEquals(0.0, bee.getPrevPosition().getZ(), EPSILON);
    }

    private static BeeHandler claimingHandler(V3 claim) {
        return new BeeHandler() {
            @Override
            public int getPriority() {
                return 0;
            }

            @Override
            public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
                return claim;
            }
        };
    }

    // ---------------------------------------------------------------- targeting

    @Test
    void aClaimedTargetIsHandedStraightToTheBee() {
        TestBees.StubController controller = new TestBees.StubController();
        var claimed = new V3(7, 8, 9);
        controller.registerHandler(claimingHandler(claimed));
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        controller.move(PLAYER, 0, bee, 1.0F);

        assertSame(claimed, bee.getTarget(),
                "move() stores the handler's V3 by reference, exactly as the monolith did");
    }

    @Test
    void aDeclinedTargetIsNotStoredOnTheBee() {
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        controller.move(PLAYER, 0, bee, 1.0F);

        assertNull(bee.getTarget(),
                "the swarm fallback sets the target locally; only a handler writes it onto the bee");
    }

    // ---------------------------------------------------------------- arrival

    @Test
    void isTargetReachedUsesASquaredDistanceOfOneHundredth() {
        // squaredDistance <= 0.01, i.e. within 0.1 blocks.
        //
        // The three negative cases are spread deliberately. A single one is not enough: 0.2 * 0.2
        // is 0.04000000000000001, so with only 0.05 / 0.2 the test still passes when the threshold
        // is loosened from 0.01 to 0.04. 0.15 squares to 0.0225, which is clear of both ends, so
        // the mutation is caught. The exact 0.1 boundary is avoided because 0.1 * 0.1 is
        // 0.010000000000000002 in binary floating point and would test the ULP, not the rule.
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        bee.setTarget(new V3(0.05, 0, 0));
        assertTrue(controller.isTargetReached(bee), "squared 0.0025 is inside");

        bee.setTarget(new V3(0.15, 0, 0));
        assertFalse(controller.isTargetReached(bee), "squared 0.0225 is outside 0.01");

        bee.setTarget(new V3(0.2, 0, 0));
        assertFalse(controller.isTargetReached(bee), "squared 0.0400 is well outside");
    }

    @Test
    void theArrivalThresholdIsNotLoosenedByFourTimes() {
        // The single assertion a reviewer has to be able to mutate: change 0.01 to 0.04 in
        // BeeEntityController.isTargetReached and this fails. 0.01 gates arrival for BOTH handlers,
        // and every income figure in the plan is a function of it.
        TestBees.StubController controller = new TestBees.StubController();
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        for (double distance : new double[]{0.15, 0.2, 0.5, 1.0}) {
            bee.setTarget(new V3(distance, 0, 0));
            assertFalse(controller.isTargetReached(bee),
                    "a bee " + distance + " blocks out has not arrived");
        }
    }

    @Test
    void isTargetReachedIsFalseUntilTheBeeHasATarget() {
        TestBees.StubController controller = new TestBees.StubController();

        assertFalse(controller.isTargetReached(new TestBees.StubBee(new V3(0, 0, 0))));
        assertFalse(controller.isTargetReached(new TestBees.StubBee(null)));
    }

    // ---------------------------------------------------------------- pollen

    /**
     * The two pollen ids, verbatim from the monolith and both live on this platform.
     *
     * <p>38 is {@code Material.RED_ROSE} — {@code RED_ROSE} is the <b>1.12.2</b> name; 1.13 renamed
     * it to {@code POPPY}, which does not exist here. 3154 is a Cristalix custom block called
     * {@code torchflower}, not a lilac, and it has no {@code Material} at all. Verified by running
     * the resolved platform jars; see {@code BeeEntityController.POLLEN_ID}.
     */
    @Test
    void pollenIdIsRedRoseAndTheCustomTorchflowerBlock() {
        assertEquals(List.of(38, 3154), List.copyOf(BeeEntityController.POLLEN_ID));
        assertTrue(BeeEntityController.isPollenBlock(38));
        assertTrue(BeeEntityController.isPollenBlock(3154));
    }

    @Test
    void pollenBlockRejectsEverythingElseIncludingTheUnloadedChunkSentinel() {
        assertFalse(BeeEntityController.isPollenBlock(-1),
                "the monolith's unloaded-chunk answer, which meant 'not pollen'");
        assertFalse(BeeEntityController.isPollenBlock(0), "air");
        assertFalse(BeeEntityController.isPollenBlock(175), "the flat-scheme id someone might guess");
        assertFalse(BeeEntityController.isPollenBlock(37), "adjacent to 38, to catch an off-by-one");
        assertFalse(BeeEntityController.isPollenBlock(3153), "adjacent to 3154");
        assertFalse(BeeEntityController.isPollenBlock(Integer.MAX_VALUE));
    }

    @Test
    void theDoubleOverloadNarrowsToBlockCoordinates() {
        TestBees.StubController controller = new TestBees.StubController();
        controller.pollen = true;

        controller.isPollen(PLAYER, 0.9, 64.5, -0.9);

        assertEquals(1, controller.blockQueries);
        // A (int) cast truncates toward zero: -0.9 becomes 0, not -1. That is what the monolith's
        // double getBlockId overload did, and changing it to Math.floor would move every target
        // block on a negative axis by one.
        assertEquals(0, controller.lastX);
        assertEquals(64, controller.lastY);
        assertEquals(0, controller.lastZ);
    }

    @Test
    void thePollenCheckIsTheOnlyWorldQueryTheGatherHandlerMakes() {
        TestBees.StubController controller = new TestBees.StubController();
        controller.playerPosition = new V3(0, 64, 0);
        controller.pollen = true;
        var gather = TestBees.newGatherHandler(controller);
        var bee = new TestBees.StubBee(new V3(0, 64, 0));

        // First call: no cached data, so the handler runs its search and finds a pollen block
        // on the very first y it tries.
        assertNotNull(gather.handle(PLAYER, 0, bee));
        assertEquals(1, controller.blockQueries);
        assertEquals(64, controller.lastY, "it starts at the player's own y and works down");
    }

}
