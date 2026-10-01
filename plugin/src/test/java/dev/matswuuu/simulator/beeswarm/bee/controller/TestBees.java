package dev.matswuuu.simulator.beeswarm.bee.controller;

import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeGatherHandler;
import dev.matswuuu.simulator.beeswarm.bee.controller.handler.BeeHiveHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.handler.BeeAttackHandler;
import dev.matswuuu.simulator.beeswarm.util.TimeUtil;
import dev.matswuuu.simulator.beeswarm.util.V3;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Test doubles for the bee handler chain, shared by the controller, priority and handler tests in
 * both {@code bee.controller} and {@code bee.controller.handler}. Public so the handler tests can
 * reach it across the package boundary; test source only.
 *
 * <p>Nothing here touches Bukkit. The chain is deliberately written so that the only platform
 * coupling is the two abstract hooks on {@link BeeEntityController}, which is what lets the whole
 * AI be unit-tested on this module's test classpath.
 */
public final class TestBees {

    private TestBees() {
    }

    /**
     * Component-wise equality for two {@code V3} lists.
     *
     * <p><b>Never use {@code assertEquals(listA, listB)} on {@code V3} lists.</b> {@code V3}
     * deliberately has no {@code equals}/{@code hashCode} — see its class comment — so list
     * equality is element-wise <em>identity</em> and two structurally identical areas built by two
     * {@code getArea} calls compare unequal. A test written the obvious way would be asserting
     * that the two calls returned the same objects.
     */
    public static void assertSameComponents(List<V3> expected, List<V3> actual) {
        Assertions.assertEquals(expected.size(), actual.size(),
                "different sizes: " + expected.size() + " vs " + actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertComponents(expected.get(i), actual.get(i), "index " + i);
        }
    }

    /** Single-vector form of {@link #assertSameComponents(List, List)}, for the same reason. */
    public static void assertComponents(V3 expected, V3 actual) {
        assertComponents(expected, actual, "value");
    }

    private static void assertComponents(V3 expected, V3 actual, String what) {
        Assertions.assertAll(what + ": expected " + expected + " but was " + actual,
                () -> Assertions.assertEquals(expected.getX(), actual.getX(), "x"),
                () -> Assertions.assertEquals(expected.getY(), actual.getY(), "y"),
                () -> Assertions.assertEquals(expected.getZ(), actual.getZ(), "z"));
    }

    /**
     * Pins {@link dev.matswuuu.simulator.beeswarm.util.TimeUtil#currentTimeMillis}, so
     * {@code TimeRandomUtils} returns a known cell, and restores it afterwards.
     *
     * <p>{@code TimeRandomUtils} is a global 3-second bucket, not a random picker, so any test that
     * asserts <em>which</em> cell a bee picks has to pin the clock. Call this only from a test that
     * has already asserted the outcome is clock-independent.
     */
    public static void pinClock() {
        TimeUtil.currentTimeMillis = 0L;
    }

    public static void releaseClock() {
        TimeUtil.currentTimeMillis = -1L;
    }

    /**
     * Asserts {@code actual} lies strictly between {@code from} and {@code to}, on the straight
     * line between them. This is the shape of a single {@code move} step: the bee travels a
     * fraction of the way to its cell, so a real assertion about the swarm fallback is "on the
     * segment, and not at either end", not a hardcoded coordinate.
     */
    public static void assertStrictlyOnSegment(V3 from, V3 to, V3 actual) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        double segment = Math.sqrt(dx * dx + dy * dy + dz * dz);
        Assertions.assertTrue(segment > 0, "degenerate segment from " + from + " to " + to);

        double travelled = 0;
        for (int axis = 0; axis < 3; axis++) {
            travelled += (component(actual, axis) - component(from, axis))
                    * (component(actual, axis) - component(from, axis));
        }
        travelled = Math.sqrt(travelled);
        Assertions.assertTrue(travelled > 0 && travelled < segment,
                "expected a point strictly between " + from + " and " + to + ", got " + actual
                        + " at " + travelled + " of " + segment);

        // Collinear: the cross product of the segment and the travelled vector must vanish.
        Assertions.assertEquals(0.0, collinearity(dx, dy, dz,
                        component(actual, 0) - component(from, 0),
                        component(actual, 1) - component(from, 1),
                        component(actual, 2) - component(from, 2)),
                "not on the segment: " + actual);
    }

    private static double component(V3 v, int axis) {
        return switch (axis) {
            case 0 -> v.getX();
            case 1 -> v.getY();
            default -> v.getZ();
        };
    }

    private static double collinearity(double ax, double ay, double az,
                                       double bx, double by, double bz) {
        return Math.abs(ay * bz - az * by)
                + Math.abs(az * bx - ax * bz)
                + Math.abs(ax * by - ay * bx);
    }

    /** A {@link BeeEntityController} with the world hooks stubbed and its handler chain readable. */
    public static class StubController extends BeeEntityController {

        public V3 playerPosition = new V3(0, 0, 0);
        public boolean pollen = false;
        public int blockQueries = 0;
        public int lastX;
        public int lastY;
        public int lastZ;

        @Override
        public V3 getPlayerPosition(UUID playerId) {
            return playerPosition;
        }

        @Override
        public boolean isPollen(UUID playerId, int x, int y, int z) {
            blockQueries++;
            lastX = x;
            lastY = y;
            lastZ = z;
            return pollen;
        }

        public List<BeeHandler> order() {
            return new ArrayList<>(handlers);
        }
    }

    /** A mutable {@link EntityBee} whose setters store exactly what they are given. */
    public static final class StubBee implements EntityBee {

        public long bond = 0L;
        public boolean gifted = false;
        public int level = 1;
        public float speed = DEFAULT_SPEED;

        public V3 target;
        public V3 position;
        public V3 prevPosition;
        public float yaw;
        public float pitch;

        public StubBee() {
        }

        public StubBee(V3 position) {
            this.position = position;
            this.prevPosition = position;
        }

        @Override
        public long getBond() {
            return bond;
        }

        @Override
        public boolean isGifted() {
            return gifted;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public float getSpeed() {
            return speed;
        }

        @Override
        public V3 getTarget() {
            return target;
        }

        @Override
        public void setTarget(V3 target) {
            this.target = target;
        }

        @Override
        public V3 getPosition() {
            return position;
        }

        @Override
        public void setPosition(V3 position) {
            this.position = position;
        }

        @Override
        public V3 getPrevPosition() {
            return prevPosition;
        }

        @Override
        public void setPrevPosition(V3 prevPosition) {
            this.prevPosition = prevPosition;
        }

        @Override
        public void setYaw(float yaw) {
            this.yaw = yaw;
        }

        @Override
        public void setPitch(float pitch) {
            this.pitch = pitch;
        }
    }

    public static BeeHiveHandler newHiveHandler(BeeEntityController controller) {
        return new BeeHiveHandler(controller) {
            @Override
            public V3 getHiveSlotPosition(int beeIndex) {
                return new V3(0, 0, 0);
            }

            @Override
            public void makeHoney(UUID playerId, int beeIndex) {
            }
        };
    }

    public static BeeGatherHandler newGatherHandler(BeeEntityController controller) {
        return new BeeGatherHandler(controller) {
            @Override
            public void gather(UUID playerId, int beeIndex, V3 block) {
            }
        };
    }

    /**
     * A {@link BeeAbilityHandler} that always claims with {@code target}, so the chain tests can put
     * one in the middle and prove it is consulted.
     *
     * <p>{@link BeeAbilityHandler}'s two hooks are {@code protected}, so an anonymous subclass in
     * another package can override them — this factory lives here rather than in
     * {@code BeeAbilityHandlerTest} because {@code HandlerPriorityTest} needs the same double from
     * the other side of the package boundary, and one double the two agree on is what makes "the
     * ability handler sits between Hive and Gather" a claim about the chain rather than about two
     * separately-written stubs.
     */
    public static BeeAbilityHandler newAbilityHandler(BeeEntityController controller, V3 target) {
        return new BeeAbilityHandler(controller) {
            @Override
            protected V3 getToken(UUID playerId, int beeIndex) {
                return target;
            }

            @Override
            protected void spawnToken(UUID playerId, int beeIndex) {
            }
        };
    }

    /**
     * The same double, but declining — {@code null} from {@code getToken} — which is what an idle
     * player looks like to the chain, and what lets a test reach the handler after it.
     */
    public static BeeAbilityHandler newDecliningAbilityHandler(BeeEntityController controller) {
        return newAbilityHandler(controller, null);
    }

    /**
     * A {@link BeeAttackHandler} that claims with {@code target} whenever it is given at least one
     * mob, so the chain tests can put one between the ability handler and gather and prove it is
     * consulted.
     *
     * <p>One mob, always the same {@code target}, and {@link BeeAttackHandler}'s hooks are
     * {@code protected} so an anonymous subclass in another package can override all three. The
     * counter is how {@link #newRecordingAttackHandler} tells an attack happened from a mere claim.
     *
     * <p>Nothing in production constructs one: see {@link BeeAttackHandler}'s class comment for why
     * there is no source of mobs on this platform, and {@code BeeAttackHandlerTest} for the same
     * reasoning from the handler's side.
     */
    public static BeeAttackHandler newAttackHandler(BeeEntityController controller, V3 target) {
        return newRecordingAttackHandler(controller, target).handler;
    }

    /**
     * The same, with the counters the attack tests need: how many times {@code attack} was called
     * and with which bee index.
     *
     * <p>A record holding a {@link V3} would compare by identity, so the two handlers the record
     * exposes are the real objects and the counters are plain ints.
     */
    public static AttackProbe newRecordingAttackHandler(BeeEntityController controller, V3 target) {
        AttackProbe probe = new AttackProbe();
        probe.handler = new BeeAttackHandler(controller) {
            @Override
            protected SortedMap<V3, Integer> getTargetMobs(UUID playerId) {
                if (target == null) {
                    return Collections.emptySortedMap();
                }
                // An explicit comparator, and NOT new TreeMap<>(): V3 has no Comparable and no
                // equals/hashCode, so a natural-order TreeMap throws ClassCastException from
                // put(). The monolith had the same constraint and the same answer - its
                // getTargetMobs built `new TreeMap<>(Comparator.comparingDouble(o ->
                // o.squaredDistance(playerPosition)))` - and one mob makes any total order correct.
                SortedMap<V3, Integer> mobs = new TreeMap<>((a, b) -> 0);
                mobs.put(target, 0);
                return mobs;
            }

            @Override
            protected V3 getBeePosition(UUID playerId, int beeIndex, int targetIndex) {
                probe.beePositions.add(beeIndex);
                return target;
            }

            @Override
            protected void attack(UUID playerId, int beeIndex) {
                probe.attacks.add(beeIndex);
            }
        };
        return probe;
    }

    /** The doubles one attack handler exposes, plus what its two hooks recorded. */
    public static final class AttackProbe {

        /** {@code null} until {@link #newRecordingAttackHandler} has built it. */
        public BeeAttackHandler handler;

        /** The bee indices {@code getBeePosition} was asked for, in order. */
        public final List<Integer> beePositions = new ArrayList<>();

        /** The bee indices {@code attack} was called for, in order. */
        public final List<Integer> attacks = new ArrayList<>();

    }

}
