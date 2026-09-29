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

    private BeeGatherHandler handler() {
        return new BeeGatherHandler(controller) {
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
