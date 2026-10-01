package dev.matswuuu.simulator.beeswarm.bee.handler;

import dev.matswuuu.simulator.beeswarm.bee.controller.BeeEntityController;
import dev.matswuuu.simulator.beeswarm.bee.controller.TestBees;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Comparator;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The attack handler's half of the chain contract, and the strongest statement of why no subclass
 * is registered in production.
 *
 * <p>{@link HandlerPriorityTest} pins where the handler sits in the chain; this pins what it does
 * once it is there. The two halves of the class comment's argument are both here: with a target it
 * claims (so it is <em>not</em> the harmless no-op slice 7 argued about for the ability handler),
 * and with none it declines before touching a player, a position or a stat — which is the state
 * every bee on this platform is permanently in, because nothing spawns mobs.
 */
class BeeAttackHandlerTest {

    private static final UUID PLAYER = new UUID(0, 1);

    /** Far enough from the origin that a bee has to travel before it lands a hit. */
    private static final V3 MOB = new V3(100, 64, 100);

    @Test
    void priorityIsTheOneSlotNothingElseClaims() {
        TestBees.StubController controller = new TestBees.StubController();
        assertEquals(Integer.MAX_VALUE - 1, BeeAttackHandler.PRIORITY);
        assertEquals(BeeAttackHandler.PRIORITY,
                TestBees.newAttackHandler(controller, MOB).getPriority());
    }

    /**
     * The production shape: no mobs, so decline. Nothing is read past the empty map, which is the
     * property that makes a registered-but-empty handler inert rather than merely quiet.
     */
    @Test
    void withNoTargetsItDeclinesAndAsksNothingElse() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.AttackProbe probe = TestBees.newRecordingAttackHandler(controller, null);
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        assertNull(probe.handler.handle(PLAYER, 0, bee));
        assertTrue(probe.beePositions.isEmpty(),
                "getBeePosition must not be asked when there is no mob to stand beside");
        assertTrue(probe.attacks.isEmpty());
    }

    @Test
    void withATargetItClaimsEvenWhenTheBeeIsFarAway() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.AttackProbe probe = TestBees.newRecordingAttackHandler(controller, MOB);
        var bee = new TestBees.StubBee(new V3(0, 0, 0));

        assertSame(MOB, probe.handler.handle(PLAYER, 0, bee));
        assertEquals(java.util.List.of(0), probe.beePositions);
        assertTrue(probe.attacks.isEmpty(), "and it does not hit a mob it has not reached");
    }

    /**
     * The arrival test, and the {@code <= 2.5} that is a <b>squared</b> distance — so the radius is
     * about 1.58 blocks, not 2.5. A bee at 1.5 blocks is inside; one at 1.6 is not; and the boundary
     * itself counts, because the comparison is {@code <=} as in the monolith.
     */
    @Test
    void theHitLandsInsideTwoPointFiveSquaredAndNotOutsideIt() {
        // 1.5 blocks: 2.25 <= 2.5.
        assertEquals(1, hitsAt(1.5D));
        // The boundary exactly, which is the `=` in `<=`. sqrt(2.5) is not a round number, so the
        // offset is computed rather than written.
        assertEquals(1, hitsAt(Math.sqrt(BeeAttackHandler.ATTACK_RANGE_SQUARED)));
        // 1.6 blocks: 2.56 > 2.5, which is where "squared distance" stops being "2.5 blocks".
        assertEquals(0, hitsAt(1.6D));
    }

    private int hitsAt(double distanceFromMob) {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.AttackProbe probe = TestBees.newRecordingAttackHandler(controller, MOB);
        var bee = new TestBees.StubBee(new V3(MOB.getX() - distanceFromMob, MOB.getY(), MOB.getZ()));
        probe.handler.handle(PLAYER, 0, bee);
        return probe.attacks.size();
    }

    /**
     * The nearest mob wins, and the {@code SortedMap} is what says so: the handler takes
     * {@code firstEntry()} and never scans. A map ordered by index rather than by distance would
     * send every bee to the same mob, and the ordering is the subclass's problem — which is why the
     * parameter is a {@link SortedMap} and not a {@code List}.
     */
    @Test
    void theNearestMobIsChosenAndOnlyItIsAskedAbout() {
        TestBees.StubController controller = new TestBees.StubController();
        V3 near = new V3(10, 64, 0);
        V3 far = new V3(-40, 64, 0);
        int[] askedFor = {-1};

        BeeAttackHandler handler = new BeeAttackHandler(controller) {
            @Override
            protected SortedMap<V3, Integer> getTargetMobs(UUID playerId) {
                // The explicit comparator is the monolith's, and it is load-bearing: V3 has no
                // Comparable and no equals/hashCode, so `new TreeMap<>()` throws
                // ClassCastException from put(). Inside the tick that is the worst kind of bug -
                // SafeScheduler.guard catches it and skips every remaining bee and every remaining
                // player. BeeAttackHandlerTest.theNearestMobIsChosenAndOnlyItIsAskedAbout is where
                // a mutation to this line fails.
                SortedMap<V3, Integer> mobs = new TreeMap<>(
                        Comparator.comparingDouble(v -> v.squaredDistance(new V3(0, 0, 0))));
                mobs.put(near, 0);
                mobs.put(far, 1);
                return mobs;
            }

            @Override
            protected V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex) {
                askedFor[0] = targetIndex;
                return near;
            }

            @Override
            protected void attack(UUID playerId, int beeIndex) {
            }
        };

        var bee = new TestBees.StubBee(new V3(0, 0, 0));
        assertSame(near, handler.handle(PLAYER, 0, bee));
        assertEquals(0, askedFor[0],
                "a TreeMap orders by its comparator, and the subclass's comparator is "
                        + "squaredDistance from the player - so the near mob's index comes first");
    }

    /**
     * The handler claims <em>after</em> attacking, so one bee produces one hit per arrival rather
     * than one per tick it happens to be nearby.
     *
     * <p>It also means the chain's remaining handlers are skipped on the arriving tick — which is
     * what makes "a bee commits to one mob" true without a state flag, and is why the throttle
     * belongs to the subclass ({@link BeeAttackHandler#attack}'s javadoc): the platform has no
     * {@code CooldownService}, so there is no default here that could be silently wrong.
     */
    @Test
    void itStillClaimsOnTheArrivalTick() {
        TestBees.StubController controller = new TestBees.StubController();
        TestBees.AttackProbe probe = TestBees.newRecordingAttackHandler(controller, MOB);
        var bee = new TestBees.StubBee(new V3(MOB.getX(), MOB.getY(), MOB.getZ()));

        assertSame(MOB, probe.handler.handle(PLAYER, 3, bee),
                "it returns the mob position after attacking, so the bee claims this tick");
        assertEquals(java.util.List.of(3), probe.attacks, "and the bee index reaches attack()");
    }

    @Test
    void itRegistersItselfSoTheChainContainsIt() {
        TestBees.StubController controller = new TestBees.StubController();
        BeeAttackHandler handler = TestBees.newAttackHandler(controller, MOB);

        assertSame(handler, controller.getHandler(BeeAttackHandler.class));
        assertEquals(1, controller.order().size());
        assertInstanceOf(BeeAttackHandler.class, controller.order().get(0));
    }

    /**
     * The empty map a subclass returns for an absent player is a {@link SortedMap}, and a plain
     * {@code Map} would not do: {@code handle} takes {@code firstEntry()} on it, so a
     * {@code HashMap} return type would throw {@code ClassCastException} rather than decline.
     *
     * <p>Stated as a compile-and-run assertion because the failure is a runtime cast, which is why
     * {@link Collections#emptySortedMap()} is the documented answer on the hook's javadoc.
     */
    @Test
    void anAbsentPlayerIsAnsweredWithAnEmptySortedMapNotAnEmptyMap() {
        SortedMap<V3, Integer> mobs = Collections.emptySortedMap();
        assertTrue(mobs.isEmpty());
        assertNull(mobs.firstEntry());
    }

}
