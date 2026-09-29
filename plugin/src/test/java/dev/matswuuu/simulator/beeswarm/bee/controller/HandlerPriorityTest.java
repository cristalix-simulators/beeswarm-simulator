package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Pins the handler chain's order.
 *
 * <p><b>The order is inverted relative to intuition and that is not a bug.</b> The monolith gives
 * Gather {@code Integer.MAX_VALUE} and Hive {@code Integer.MAX_VALUE - 2}, then sorts
 * {@link BeeEntityController#registerHandler} <em>ascending</em> — so Hive is evaluated first and
 * Gather last. Both numbers and the ascending sort are ported verbatim. Renumbering them so that
 * "gather runs before hive" reads naturally would reorder the AI, and Task 12's tick loop and the
 * hand-off of a claiming handler both depend on this order.
 */
class HandlerPriorityTest {

    @Test
    void prioritiesMatchTheMonolithVerbatim() {
        TestBees.StubController controller = new TestBees.StubController();
        assertEquals(Integer.MAX_VALUE - 2, TestBees.newHiveHandler(controller).getPriority());
        assertEquals(Integer.MAX_VALUE, TestBees.newGatherHandler(controller).getPriority());
    }

    @Test
    void hiveIsEvaluatedBeforeGather() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newGatherHandler(controller);

        assertEquals(2, controller.order().size());
        assertInstanceOf(BeeHiveHandler.class, controller.order().get(0));
        assertInstanceOf(BeeGatherHandler.class, controller.order().get(1));
    }

    /**
     * The load-bearing half of the ordering test. Registering the handlers in the <em>opposite</em>
     * order must still leave Hive first, which can only be true because {@code registerHandler}
     * sorts by priority — not because of construction order, and not because of anything else in
     * the test.
     */
    @Test
    void orderComesFromTheSortNotFromRegistrationOrder() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newGatherHandler(controller);
        TestBees.newHiveHandler(controller);

        assertInstanceOf(BeeHiveHandler.class, controller.order().get(0));
        assertInstanceOf(BeeGatherHandler.class, controller.order().get(1));
    }

    @Test
    void getHandlerFindsByAssignableType() {
        TestBees.StubController controller = new TestBees.StubController();
        BeeHiveHandler hive = TestBees.newHiveHandler(controller);
        BeeGatherHandler gather = TestBees.newGatherHandler(controller);

        assertSame(hive, controller.getHandler(BeeHiveHandler.class));
        assertSame(gather, controller.getHandler(BeeGatherHandler.class));
        // isAssignableFrom, so an interface lookup works too.
        assertSame(hive, controller.getHandler(BeeHandler.class));
    }

    @Test
    void getHandlerReturnsNullForAnUnregisteredHandlerType() {
        TestBees.StubController controller = new TestBees.StubController();
        assertNull(controller.getHandler(BeeHiveHandler.class));
    }

    /**
     * A handler that declines ({@code handle} returns {@code null}) must fall through to the next
     * one, and the first non-null target wins — later handlers are not consulted at all. This is
     * the contract {@code move} relies on, and it is what makes the chain extensible without
     * touching {@code BeeEntityController}: a later wave adds a handler and the loop is unchanged.
     */
    @Test
    void aHandlerThatDeclinesIsSkippedAndTheFirstClaimWins() {
        TestBees.StubController controller = new TestBees.StubController();
        List<String> consulted = new ArrayList<>();
        controller.registerHandler(recording(consulted, "low", Integer.MIN_VALUE, null));
        controller.registerHandler(recording(consulted, "high", Integer.MAX_VALUE, new V3(9, 9, 9)));

        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.move(new UUID(0, 0), 0, bee, 1.0F);

        assertEquals(List.of("low", "high"), consulted);
        assertNotNull(bee.getTarget(), "the claiming handler's target must become the bee's target");
        assertEquals(9.0, bee.getTarget().getX());
    }

    private static BeeHandler recording(List<String> consulted, String name, int priority, V3 claim) {
        return new BeeHandler() {
            @Override
            public int getPriority() {
                return priority;
            }

            @Override
            public V3 handle(UUID playerId, int beeIndex, EntityBee bee) {
                consulted.add(name);
                return claim;
            }
        };
    }

}
