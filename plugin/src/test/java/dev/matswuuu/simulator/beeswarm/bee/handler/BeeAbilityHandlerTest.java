package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The ability handler's half of the chain, and the priority tie it creates.
 *
 * <p><b>Read this as a test about {@code ServerBeeAbilityHandler}, which does not exist.</b>
 * Nothing constructs a {@link BeeAbilityHandler} in production — see its class comment for why
 * registering a subclass today would cost players their swarm formation and their pollen trips and
 * pay nothing for it. So the ordering claims below are about the contract the Wave 3 handler will
 * inherit, pinned now rather than discovered as a silently reordered AI later.
 */
class BeeAbilityHandlerTest {

    private static final UUID PLAYER_ID = new UUID(7, 7);
    private static final V3 TOKEN = new V3(3, 64, 3);

    /** Records every {@code handle} call so a test can see who was consulted. */
    private static class Recording extends BeeAbilityHandler {

        private final List<String> consulted;
        private final String name;
        private final V3 token;
        private int spawns;

        Recording(TestBees.StubController controller, List<String> consulted, String name,
                  V3 token) {
            super(controller);
            this.consulted = consulted;
            this.name = name;
            this.token = token;
        }

        @Override
        protected V3 getToken(UUID playerId, int beeIndex) {
            consulted.add(name);
            return token == null ? null : token.copy();
        }

        @Override
        protected void spawnToken(UUID playerId, int beeIndex) {
            spawns++;
        }
    }

    @Test
    void thePriorityIsTheMonolithsVerbatim() {
        assertEquals(Integer.MAX_VALUE - 2, BeeAbilityHandler.PRIORITY);
        assertEquals(Integer.MAX_VALUE - 2, TestBees.newAbilityHandler(
                new TestBees.StubController(), TOKEN).getPriority());
    }

    @Test
    void itTiesWithTheHiveHandler() {
        // The whole reason the ordering tests below have to be written the way they are. The two
        // numbers are EQUAL, so the chain's ascending sort cannot order them at all and
        // List.sort's stability is the only thing that decides. Asserting the tie is the precondition
        // for every ordering claim in this class.
        TestBees.StubController controller = new TestBees.StubController();
        BeeHiveHandler hive = TestBees.newHiveHandler(controller);
        BeeAbilityHandler ability = TestBees.newAbilityHandler(controller, TOKEN);

        assertEquals(hive.getPriority(), ability.getPriority(),
                "Hive and Ability are both Integer.MAX_VALUE - 2, so nothing but registration order "
                        + "separates them");
        assertEquals(BeeAbilityHandler.PRIORITY, hive.getPriority());
    }

    @Test
    void itRegistersItselfAndSitsBetweenHiveAndGather() {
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
     * The load-bearing half. Hive and the ability handler are tied, so the order can only be
     * "Hive first" because it was registered first — and the composition root <em>must</em> register
     * it first, because {@code PollenConversionService} reads the chain back through
     * {@code getHandler(BeeHiveHandler.class)} and a handler built later would answer {@code null} on
     * a path that is in fact wired. Building them the other way round has to produce the other order,
     * which is what makes the first test a claim about the AI rather than about construction order.
     */
    @Test
    void theHiveWinsTheTieByBeingRegisteredFirst() {
        TestBees.StubController hiveFirst = new TestBees.StubController();
        TestBees.newHiveHandler(hiveFirst);
        TestBees.newAbilityHandler(hiveFirst, TOKEN);
        assertInstanceOf(BeeHiveHandler.class, hiveFirst.order().get(0));
        assertInstanceOf(BeeAbilityHandler.class, hiveFirst.order().get(1));

        TestBees.StubController abilityFirst = new TestBees.StubController();
        TestBees.newAbilityHandler(abilityFirst, TOKEN);
        TestBees.newHiveHandler(abilityFirst);
        assertInstanceOf(BeeAbilityHandler.class, abilityFirst.order().get(0));
        assertInstanceOf(BeeHiveHandler.class, abilityFirst.order().get(1));
    }

    @Test
    void aDecliningAbilityHandlerLetsTheChainThroughToGather() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.newHiveHandler(controller);
        TestBees.newDecliningAbilityHandler(controller);
        TestBees.newGatherHandler(controller);

        List<String> consulted = new ArrayList<>();
        BeeHandler gather = controller.getHandler(BeeGatherHandler.class);
        TestBees.StubBee bee = new TestBees.StubBee(new V3(0, 0, 0));
        // An idle player: no hive, no ability, no gather target. The ability handler declines and the
        // swarm formation fallback owns the tick.
        assertNull(gather.handle(PLAYER_ID, 0, bee));
        assertTrue(consulted.isEmpty());
    }

    @Test
    void aClaimingAbilityHandlerShortCircuitsEverythingAfterIt() {
        TestBees.StubController controller = new TestBees.StubController();
        List<String> consulted = new ArrayList<>();
        TestBees.newHiveHandler(controller);
        Recording ability = new Recording(controller, consulted, "ability", TOKEN);
        // A second handler at a LOWER priority, so the sort really does put it after the ability
        // handler; it declines, which is what makes "was it consulted" the interesting assertion.
        Recording gather = new Recording(controller, consulted, "gather", null) {
            @Override
            public int getPriority() {
                return Integer.MAX_VALUE;
            }
        };

        TestBees.StubBee bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.move(PLAYER_ID, 0, bee, 1.0F);

        assertEquals(List.of("ability"), consulted,
                "a claiming handler stops the walk, so gather is never consulted");
        assertNotNull(bee.getTarget());
        assertEquals(3.0, bee.getTarget().getX(), "the claiming handler's target became the bee's");
        assertEquals(0, gather.spawns);
        assertEquals(0, ability.spawns, "the bee is nowhere near the token yet");
    }

    @Test
    void arrivingSpawnsTheTokenAndStillClaimsTheTick() {
        TestBees.StubController controller = new TestBees.StubController();
        List<String> consulted = new ArrayList<>();
        Recording ability = new Recording(controller, consulted, "ability", TOKEN);

        // The bee is already standing on the token, so this is the arrival branch. The monolith
        // returns the token position anyway, so the bee keeps claiming the tick and the chain does
        // not fall through - that is what makes "one arrival, one ability" true without a flag.
        TestBees.StubBee bee = new TestBees.StubBee(new V3(3, 64, 3));
        V3 handled = ability.handle(PLAYER_ID, 0, bee);

        assertEquals(1, ability.spawns);
        assertNotNull(handled, "the handler still claims the tick it produced the ability on");
        assertEquals(3.0, handled.getX());
        assertEquals(64.0, handled.getY());
    }

    @Test
    void justInsideAndJustOutsideTheArrivalThreshold() {
        // squaredDistance < 0.01 is the monolith's comparison and is STRICTER than the <= 0.01 both
        // sibling handlers use, so a bee at exactly 0.1 blocks does not arrive. Pinned because the
        // difference is invisible and a "fix" to <= would change nothing observable while losing the
        // one thing this class has to be faithful about.
        TestBees.StubController controller = new TestBees.StubController();
        Recording outside = new Recording(controller, new ArrayList<>(), "outside", TOKEN);
        TestBees.StubBee atThreshold = new TestBees.StubBee(new V3(3.1, 64, 3));
        outside.handle(PLAYER_ID, 0, atThreshold);
        assertEquals(0, outside.spawns, "0.1 blocks away is squaredDistance 0.01, which is not < 0.01");

        Recording inside = new Recording(controller, new ArrayList<>(), "inside", TOKEN);
        TestBees.StubBee justInside = new TestBees.StubBee(new V3(3.05, 64, 3));
        inside.handle(PLAYER_ID, 0, justInside);
        assertEquals(1, inside.spawns, "0.05 blocks away is squaredDistance 0.0025");
    }

    @Test
    void aDecliningHandlerIsSkippedAndTheNextOneClaims() {
        TestBees.StubController controller = new TestBees.StubController();
        List<String> consulted = new ArrayList<>();
        Recording declining = new Recording(controller, consulted, "ability", null);
        Recording claiming = new Recording(controller, consulted, "gather", TOKEN);

        TestBees.StubBee bee = new TestBees.StubBee(new V3(0, 0, 0));
        controller.move(PLAYER_ID, 0, bee, 1.0F);

        assertEquals(List.of("ability", "gather"), consulted);
        assertEquals(3.0, bee.getTarget().getX());
        assertEquals(0, declining.spawns);
    }

    @Test
    void getHandlerFindsItByAssignableType() {
        TestBees.StubController controller = new TestBees.StubController();
        BeeAbilityHandler ability = TestBees.newAbilityHandler(controller, TOKEN);

        assertSame(ability, controller.getHandler(BeeAbilityHandler.class));
        // isAssignableFrom, so the chain-wide lookup still answers with whichever handler is first.
        assertSame(ability, controller.getHandler(BeeHandler.class));
    }
}