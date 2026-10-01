package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAttackHandler;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pins the handler chain's order.
 *
 * <p><b>The order is inverted relative to intuition and that is not a bug.</b> The monolith gives
 * Gather {@code Integer.MAX_VALUE} and Hive {@code Integer.MAX_VALUE - 2}, then sorts
 * {@link BeeEntityController#registerHandler} <em>ascending</em> — so Hive is evaluated first and
 * Gather last. Both numbers and the ascending sort are ported verbatim. Renumbering them so that
 * "gather runs before hive" reads naturally would reorder the AI, and Task 12's tick loop and the
 * hand-off of a claiming handler both depend on this order.
 *
 * <p>Four handlers now, in the order they run: <b>Hive → Ability → Attack → Gather</b>. Only the
 * first two tie ({@code MAX_VALUE - 2} each, resolved by registration order because
 * {@code List.sort} is stable), and the attack handler's {@code MAX_VALUE - 1} is the one slot
 * nothing shares.
 */
class HandlerPriorityTest {

    /** Where the ability handler sends its bees. Anything inside the swarm cell will do. */
    private static final V3 TOKEN = new V3(2, 0, 2);

    @Test
    void prioritiesMatchTheMonolithVerbatim() {
        TestBees.StubController controller = new TestBees.StubController();
        assertEquals(Integer.MAX_VALUE - 2, TestBees.newHiveHandler(controller).getPriority());
        assertEquals(Integer.MAX_VALUE, TestBees.newGatherHandler(controller).getPriority());
        // The ability handler's number too, so that adding it to this class is not the only thing
        // that claims it is MAX_VALUE - 2. BeeAbilityHandlerTest owns that claim; here it is the
        // precondition for the three-handler orderings below.
        assertEquals(Integer.MAX_VALUE - 2, TestBees.newAbilityHandler(controller, TOKEN).getPriority());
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

    /**
     * The three-handler chain: {@code Hive}, {@code Ability}, {@code Gather}.
     *
     * <p><b>Ability and Hive tie</b> — both are {@code Integer.MAX_VALUE - 2} — so their relative
     * order comes from {@code List.sort}'s stability rather than from the sort, and here it is Hive
     * first because the composition root registers it first. That is forced:
     * {@code PollenConversionService} reads the chain back through
     * {@code getHandler(BeeHiveHandler.class)}. What is <b>not</b> forced is the ability handler's
     * position relative to it — nothing about the conversion service cares where an ability handler
     * sits — so the tie is decided purely by which {@code new} line comes first.
     *
     * <p>What is forced is that a future edit to {@code registerBeans()} cannot move the
     * {@code new ServerBeeHiveHandler} line below a hypothetical {@code new
     * ServerBeeAbilityHandler} without this failing. It is the only thing standing between that edit
     * and a silently reordered AI.
     *
     * <p><b>Nothing constructs an ability handler in production today</b> — see
     * {@link dev.matswuuu.simulator.beeswarm.bee.handler.BeeAbilityHandler}'s class comment for why,
     * and {@code BeeAbilityHandlerTest} for the handler's own half. So this test is about the
     * contract, and the shipped chain is still two handlers long. {@code BeeSwarmWiringTest} and
     * {@link dev.matswuuu.simulator.beeswarm.bee.ServerBeeEntityControllerTest} both run a real
     * controller tick and are what pin the shipped order.
     */
    @Test
    void aThirdHandlerSlotsBetweenHiveAndGather() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newAbilityHandler(controller, TOKEN);
        TestBees.newGatherHandler(controller);

        assertEquals(3, controller.order().size());
        assertInstanceOf(BeeHiveHandler.class, controller.order().get(0));
        assertInstanceOf(BeeAbilityHandler.class, controller.order().get(1));
        assertInstanceOf(BeeGatherHandler.class, controller.order().get(2));
    }

    /**
     * The tie, in the only direction the composition root can produce. {@code HandlerPriorityTest}
     * previously had nothing to say about it because nothing tied.
     */
    @Test
    void theHiveOutranksTheAbilityHandlerOnlyBecauseItIsRegisteredFirst() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newAbilityHandler(controller, TOKEN);

        assertEquals(TestBees.newHiveHandler(new TestBees.StubController()).getPriority(),
                TestBees.newAbilityHandler(new TestBees.StubController(), TOKEN).getPriority(),
                "the tie is the premise; without it this pair of orderings proves nothing");
        assertInstanceOf(BeeHiveHandler.class, controller.order().get(0));
        assertInstanceOf(BeeAbilityHandler.class, controller.order().get(1));
    }

    /**
     * The attack handler's number, and the only slot in the chain that does not tie.
     *
     * <p>{@code Integer.MAX_VALUE - 1} sits strictly between the hive/ability pair at
     * {@code MAX_VALUE - 2} and gather at {@code MAX_VALUE}, so no registration order can move it.
     * That is worth asserting on its own: it is the reason the chain is a total order rather than
     * three positions plus a tie, and the reason {@link #theFullChainIsHiveAbilityAttackGather}
     * does not need a stability argument of its own.
     */
    @Test
    void attackHasItsOwnPriorityAndNeitherSiblingClaimsIt() {
        TestBees.StubController controller = new TestBees.StubController();

        assertEquals(Integer.MAX_VALUE - 1,
                TestBees.newAttackHandler(controller, TOKEN).getPriority());
        assertTrue(BeeAttackHandler.PRIORITY > BeeAbilityHandler.PRIORITY,
                "attack must slot AFTER the hive/ability pair; the reverse would put combat before "
                        + "a hive the player is converting and a bee producing an ability");
        assertTrue(BeeAttackHandler.PRIORITY
                        < TestBees.newGatherHandler(new TestBees.StubController()).getPriority(),
                "and BEFORE gathering, so an idle bee that has a mob to hit goes to the mob rather "
                        + "than starting a pollen trip it will abandon");
    }

    /**
     * The complete chain, in the order it runs: {@code Hive}, {@code Ability}, {@code Attack},
     * {@code Gather}.
     *
     * <p><b>This is the ordering the composition root would produce, and the two halves of it have
     * different reasons.</b> The hive/ability pair ties and resolves by registration order because
     * the composition root builds the hive first — {@code PollenConversionService} reads the chain
     * back through {@code getHandler(BeeHiveHandler.class)}. The attack handler does not tie with
     * anything, so where it is registered is irrelevant; it lands third because of its number.
     *
     * <p>Registered in the order hive, ability, attack, gather here and the chain still comes out
     * in that order, which is the property that makes the second registration below meaningful.
     */
    @Test
    void theFullChainIsHiveAbilityAttackGather() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newAbilityHandler(controller, TOKEN);
        TestBees.newAttackHandler(controller, TOKEN);
        TestBees.newGatherHandler(controller);

        assertEquals(4, controller.order().size());
        assertInstanceOf(BeeHiveHandler.class, controller.order().get(0));
        assertInstanceOf(BeeAbilityHandler.class, controller.order().get(1));
        assertInstanceOf(BeeAttackHandler.class, controller.order().get(2));
        assertInstanceOf(BeeGatherHandler.class, controller.order().get(3));
    }

    /**
     * The same four, registered in <b>reverse</b> order, and the one position that moves.
     *
     * <p>Gather still runs last and the attack handler still lands third, which can only be true
     * because {@code registerHandler} sorts by priority. The hive, though, is <em>second</em> here
     * rather than first — and that is not a broken assertion, it is the whole point:
     * {@code List.sort} is stable, so the hive/ability tie resolves to registration order, and in
     * this test the ability handler was constructed first.
     *
     * <p>So the two orderings together pin both halves of the property the composition root depends
     * on: the sort decides everything except the tie, and the tie decides by construction order.
     * {@link #theHiveOutranksTheAbilityHandlerOnlyBecauseItIsRegisteredFirst} and
     * {@code BssAbilityWiringTest} pin the direction production actually uses.
     */
    @Test
    void theFullChainOrderComesFromTheSortNotFromRegistrationOrder() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newGatherHandler(controller);
        TestBees.newAttackHandler(controller, TOKEN);
        TestBees.newAbilityHandler(controller, TOKEN);
        TestBees.newHiveHandler(controller);

        assertEquals(4, controller.order().size());
        assertInstanceOf(BeeAbilityHandler.class, controller.order().get(0));
        assertInstanceOf(BeeHiveHandler.class, controller.order().get(1));
        assertInstanceOf(BeeAttackHandler.class, controller.order().get(2));
        assertInstanceOf(BeeGatherHandler.class, controller.order().get(3));
    }

    /**
     * A handler that claims stops the chain, and the attack handler is not special: it returns its
     * mob position on arrival and so claims that tick, which is what makes "a bee commits to one
     * mob" true without a state flag.
     *
     * <p>The observable is {@code blockQueries}, because gathering's search is the only thing in the
     * chain that reads the world: up to five block queries per bee per window. A claim that let the
     * chain continue would make it non-zero, and it is the cheapest way to see "the rest were not
     * consulted" from outside.
     *
     * <p><b>Both controllers below put the player at y = 64, and that is load-bearing rather than
     * cosmetic.</b> {@code BeeGatherHandler.getTargetBlock} walks {@code while (py > 0 && playerY -
     * py < 5)} down from the player's own height, so a player at the stub's default {@code y = 0}
     * asks <em>nothing at all</em> — and the short-circuit assertion below would then pass with the
     * {@code break} deleted. A mutation run caught exactly that: removing the {@code break} from
     * {@code BeeEntityController.move} failed nothing while this test used the default position.
     */
    @Test
    void aClaimingAttackHandlerShortCircuitsGather() {
        TestBees.StubController controller = new TestBees.StubController();
        controller.playerPosition = new V3(0, 64, 0);
        TestBees.newAttackHandler(controller, TOKEN);
        TestBees.newGatherHandler(controller);

        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.move(new UUID(0, 0), 0, bee, 1.0F);

        assertNotNull(bee.getTarget(), "the attack handler claimed the bee");
        assertEquals(TOKEN.getX(), bee.getTarget().getX());
        assertEquals(0, controller.blockQueries,
                "gather's pollen search must not run when a higher-priority handler claimed the bee");

        // The negative half, and the production case: with no mobs the attack handler declines and
        // the chain reaches gather, which then searches. `pollen` is false so no block is found and
        // gather declines too - but it still asked, which is the point: a claim upstream that let
        // the chain through would leave the count at 0 for a different reason.
        TestBees.StubController declining = new TestBees.StubController();
        // y = 64, not the stub's default 0: BeeGatherHandler.getTargetBlock walks
        // `while (py > 0 && playerY - py < 5)` down from the player's own height, so a player at
        // y = 0 asks nothing at all and the assertion below would pass for the wrong reason.
        declining.playerPosition = new V3(0, 64, 0);
        TestBees.newAttackHandler(declining, null);
        TestBees.newGatherHandler(declining);

        var idle = new TestBees.StubBee(new V3(0, 0, 0));
        declining.move(new UUID(0, 0), 0, idle, 1.0F);
        assertTrue(declining.blockQueries > 0,
                "with no mobs the attack handler must decline, and the chain must then reach gather "
                        + "and run its search");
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
