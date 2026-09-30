package dev.matswuuu.simulator.beeswarm.bee.controller.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * The gathering handler's arrival-gated bob. See {@link BeeGatherHandler} for why 36 arrivals is
 * the correct answer and not a bug.
 */
class BeeGatherHandlerTest {

    private static final UUID PLAYER = new UUID(0, 0);
    private static final V3 BLOCK = new V3(-7, 64, -7);

    private TestBees.StubController controller;
    private List<V3> gathered;

    @BeforeEach
    void setUp() {
        // getArea(7)'s first cell, with the pinned clock, is (-7, 0, -7); adding the player at
        // (0, 64, 0) puts the searched block at exactly BLOCK, so the bee starts already there.
        TestBees.pinClock();
        controller = new TestBees.StubController();
        controller.playerPosition = new V3(0, 64, 0);
        controller.pollen = true;
        gathered = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        TestBees.releaseClock();
    }

    @Test
    void declinesWhenThereIsNoPollenNearby() {
        controller.pollen = false;
        var gather = handler();

        assertNull(gather.handle(PLAYER, 0, beeAtBlock()), "no pollen means no target");
        assertEquals(gathered, List.of());
    }

    @Test
    void climbsToSeventyDegreesOverThirtyFiveArrivalsThenCollects() {
        var gather = handler();
        var bee = beeAtBlock();

        int collectedOn = -1;
        for (int call = 1; call <= 40; call++) {
            gather.handle(PLAYER, 0, bee);
            if (!gathered.isEmpty()) {
                collectedOn = call;
                break;
            }
            assertEquals(call * 2F, bee.pitch,
                    "arrival " + call + " should be climbing 2 degrees per landing");
        }

        assertEquals(36, collectedOn,
                "35 arrivals climb to 70, the 36th takes the -2 branch and crosses leans >= 2");
        assertEquals(1, gathered.size());
        TestBees.assertComponents(BLOCK, gathered.get(0));
        assertEquals(68F, bee.pitch, "collection happens on the way back down");
    }

    @Test
    void spendsItsStateAfterCollecting() {
        var gather = handler();
        var bee = beeAtBlock();
        for (int call = 0; call < 36; call++) {
            gather.handle(PLAYER, 0, bee);
        }

        // The next call re-searches from scratch rather than collecting again off stale state.
        gather.handle(PLAYER, 0, bee);
        assertEquals(1, gathered.size());
        assertEquals(2F, bee.pitch, "a fresh target starts the climb over");
    }

    @Test
    void returnsTheChosenTargetSoTheBeeFliesToIt() {
        var gather = handler();
        var bee = new TestBees.StubBee(new V3(0, 64, 0));

        V3 target = gather.handle(PLAYER, 0, bee);

        TestBees.assertComponents(BLOCK, target);
    }

    @Test
    void removeDataIsSafeForAnUnknownPlayerAndBee() {
        var gather = handler();

        assertDoesNotThrow(() -> gather.removeData(PLAYER, 0));
        assertDoesNotThrow(() -> gather.removeData(new UUID(1, 1), 99));
    }

    // ---------------------------------------------------------------- the search area

    /**
     * The gather-side twin of {@code BeeEntityControllerTest.theControllersOwnAreaIsNeverMutated}.
     *
     * <p>{@code gatheringArea} is a <em>handler</em> field: one list, built once, shared by every
     * player on the server. {@code getTargetBlock} adds the player's position to the chosen cell
     * in place, so without the {@code copy()} the first player's position would permanently drag
     * the whole search grid toward them and every other player's search would start from a
     * corrupted origin. Delete the {@code .copy()} and this fails.
     */
    @Test
    void theSearchAreaIsNotDraggedTowardTheFirstPlayer() {
        var gather = handler();
        var bee = new TestBees.StubBee(new V3(0, 64, 0));

        controller.playerPosition = new V3(0, 64, 0);
        V3 first = gather.handle(PLAYER, 0, bee);

        controller.playerPosition = new V3(1000, 70, -2000);
        V3 second = gather.handle(new UUID(1, 1), 0, bee);

        // Same cell, two players: the two targets must differ by exactly the player delta.
        assertEquals(1000.0, second.getX() - first.getX(), 1e-9);
        assertEquals(6.0, second.getY() - first.getY(), 1e-9,
                "y follows the player's own y, which is where the search starts");
        assertEquals(-2000.0, second.getZ() - first.getZ(), 1e-9);
    }

    // ---------------------------------------------------------------- the window

    /**
     * The window is the most load-bearing constant in this class, and Task 12's economy argument
     * rests on it. It is 6 seconds, doubled from the monolith's 3 to restore the travel budget at
     * 20 Hz — see {@link BeeGatherHandler#GATHER_WINDOW_MILLIS}.
     *
     * <p><b>Every offset below is a literal, never {@code GATHER_WINDOW_MILLIS} itself.</b> A test
     * that steps the clock by {@code GATHER_WINDOW_MILLIS + 1} and asserts expiry passes for
     * <em>any</em> value of the constant — including {@code 30L}, which was what shipped
     * untested. Hard-coded offsets are what make a wrong window fail. That is also why these
     * offsets had to be re-timed rather than derived when the constant was doubled: 2 999 and
     * 3 001 are still boundary literals, just at 5 999 and 6 001 now.
     */
    @Test
    void theWindowIsSixSecondsWide() {
        assertEquals(6_000L, BeeGatherHandler.GATHER_WINDOW_MILLIS);
    }

    @Test
    void aTargetIsKeptInsideTheWindowAndDroppedJustOutsideIt() {
        controller.playerPosition = new V3(0, 64, 0);
        var bee = beeAtBlock();

        // 5,999 ms in: still the same target. Move the player so a re-pick is observable.
        long[] clock = {1_000_000L};
        var gather = timedHandler(clock);
        TestBees.assertComponents(BLOCK, gather.handle(PLAYER, 0, bee));
        controller.playerPosition = new V3(1000, 64, 0);
        clock[0] += 5_999L;
        V3 kept = gather.handle(PLAYER, 0, bee);
        assertEquals(-7.0, kept.getX(), 1e-9, "5,999 ms in, the stale cell is still valid");

        // The check is a strict `<`, so 6,000 ms exactly is still inside; 6,001 is not.
        clock[0] += 1L;
        assertEquals(-7.0, gather.handle(PLAYER, 0, bee).getX(), 1e-9,
                "the boundary itself is inclusive");

        clock[0] += 1L;
        assertNull(gather.handle(PLAYER, 0, bee),
                "6,001 ms in, the target is dropped and the chain falls through to the fallback");
        assertEquals(0, gathered.size());

        V3 rePicked = gather.handle(PLAYER, 0, bee);
        // The same first cell of getArea(7), (-7, 0, -7), now offset by the player's new position.
        assertEquals(993.0, rePicked.getX(), 1e-9, "and re-picked from that new position");
        assertEquals(64.0, rePicked.getY(), 1e-9);
        assertEquals(-7.0, rePicked.getZ(), 1e-9);
        assertEquals(2F, bee.pitch, "with the lean restarted");
    }

    @Test
    void anExpiredTargetIsRePickedFromThePlayersCurrentPosition() {
        long[] clock = {1_000_000L};
        controller.playerPosition = new V3(0, 64, 0);
        var gather = timedHandler(clock);
        var bee = beeAtBlock();
        gather.handle(PLAYER, 0, bee);

        controller.playerPosition = new V3(1000, 64, 0);
        // Well past the boundary either way, so this one did not need re-timing at 3s -> 6s. A
        // literal regardless, for the same tautology reason as the boundary offsets above.
        clock[0] += 9_999L;
        gather.handle(PLAYER, 0, bee);
        V3 rePicked = gather.handle(PLAYER, 0, bee);

        assertEquals(993.0, rePicked.getX(), 1e-9);
    }

    private BeeGatherHandler handler() {
        return new BeeGatherHandler(controller) {
            @Override
            public void gather(UUID playerId, int beeIndex, V3 block) {
                gathered.add(block);
            }
        };
    }

    /** The same handler with {@link BeeGatherHandler#now()} driven by {@code clock[0]}. */
    private BeeGatherHandler timedHandler(long[] clock) {
        return new BeeGatherHandler(controller) {
            @Override
            protected long now() {
                return clock[0];
            }

            @Override
            public void gather(UUID playerId, int beeIndex, V3 block) {
                gathered.add(block);
            }
        };
    }

    private static TestBees.StubBee beeAtBlock() {
        var bee = new TestBees.StubBee(BLOCK.copy());
        bee.setTarget(BLOCK.copy());
        return bee;
    }

}
