package dev.matswuuu.simulator.beeswarm.swarm;

import lombok.experimental.UtilityClass;

import java.util.List;

/**
 * Closed-form bee motion shared by the server and the client.
 *
 * <p>A pose is a pure function of what the server sent and of the server tick. The server
 * evaluates it whenever game logic needs a bee's location, the client on every frame. Nothing
 * here keeps state or integrates velocity, so the result does not depend on how often it is
 * evaluated, and a client that starts late computes the current pose directly.
 *
 * <p>A bee follows its owner ({@link #follow}) unless the server sent it on a {@link BeeFlight}
 * ({@link #fly}), which is how bees hop between flowers to gather pollen, and fly to the owner's bag
 * and into the hive to convert it.
 *
 * <p>The client runs Java 8 and the server Java 25, so the class is {@code strictfp} and uses
 * {@link StrictMath} only: {@code Math.sin} and friends may differ in the last bit between the two.
 */
@UtilityClass
public strictfp class BeeMotion {

    /**
     * {@code π(3 − √5)}: neighbours in the swarm sit a golden angle apart, so any prefix of the
     * swarm is spread evenly around the owner.
     */
    private final double GOLDEN_ANGLE = 2.399963229728653;
    private final double MIN_RADIUS = 1.4;
    /**
     * The radius grows with {@code sqrt(index)}, so a new bee never moves the others.
     */
    private final double RADIUS_STEP = 0.3;
    /**
     * The whole ring turns once a minute.
     */
    private final double ORBIT_SPEED = 2 * Math.PI / 1200;
    private final double MAX_DRIFT = 0.5;
    private final double MIN_DRIFT_PERIOD = 40;
    private final double MAX_DRIFT_PERIOD = 100;
    /**
     * Not {@code StrictMath.toRadians}, which divides by 180 on Java 8 but multiplies by a constant
     * on Java 25, so the two disagree in the last bit.
     */
    private final double RADIANS_PER_DEGREE = Math.PI / 180;
    /**
     * The bag sits this far behind the owner's feet and this high above them.
     */
    private final double BAG_BACK = 0.45;
    private final double BAG_HEIGHT = 1.0;
    /**
     * Bees at the bag scatter up to this far sideways and up or down, so the ones arriving
     * together do not overlap.
     */
    private final double BAG_SPREAD = 0.2;
    /**
     * Kept clear of the channels {@link #drift} draws from.
     */
    private final long BAG_CHANNEL = 16;
    /**
     * A leg of a flight bows upwards by this much per block it spans, up to {@link #MAX_ARC}.
     */
    private final double ARC_PER_BLOCK = 0.15;
    private final double MAX_ARC = 1.0;
    /**
     * Degrees per tick a converting bee turns at halfway through its spin.
     */
    private final double SPIN_SPEED = 30;

    /**
     * Writes where a following bee is relative to its owner's feet. Bees fly level with the
     * owner's feet, so the y offset is always zero.
     *
     * @param seed  the bee's seed
     * @param index the bee's place in the swarm
     * @param tick  the server tick, fractional on the client
     * @param out   receives the x, y and z offsets
     */
    public void follow(long seed, int index, double tick, double[] out) {
        double radius = MIN_RADIUS + RADIUS_STEP * StrictMath.sqrt(index + 0.5);
        double angle = index * GOLDEN_ANGLE + ORBIT_SPEED * tick;

        out[0] = radius * StrictMath.cos(angle) + drift(seed, 0, MAX_DRIFT, tick);
        out[1] = 0;
        out[2] = radius * StrictMath.sin(angle) + drift(seed, 2, MAX_DRIFT, tick);
    }

    /**
     * Writes where a bee takes pollen from its owner's bag, relative to the owner's feet: on their
     * back, scattered a little by the bee's seed.
     *
     * @param seed     the bee's seed
     * @param ownerYaw the owner's yaw in degrees, which turns the bag with them
     * @param out      receives the x, y and z offsets
     */
    public void bag(long seed, double ownerYaw, double[] out) {
        double yaw = ownerYaw * RADIANS_PER_DEGREE;
        double sin = StrictMath.sin(yaw);
        double cos = StrictMath.cos(yaw);
        double side = BAG_SPREAD * (2 * BeeRandom.unit(seed, BAG_CHANNEL) - 1);
        double lift = BAG_SPREAD * (2 * BeeRandom.unit(seed, BAG_CHANNEL + 1) - 1);

        // Yaw 0 faces +z, so the owner's back points to (sin, -cos) and their right to (-cos, -sin).
        out[0] = BAG_BACK * sin - side * cos;
        out[1] = BAG_HEIGHT + lift;
        out[2] = -BAG_BACK * cos - side * sin;
    }

    /**
     * Writes where a bee on a flight is, in world coordinates.
     *
     * <p>Between two waypoints the bee eases out of the first and into the second, bowing upwards
     * the more ground the leg covers. Both ends are evaluated at the tick asked for, so a waypoint
     * that moves with the owner drags its legs along without a jump, and a leg between two such
     * waypoints curves around the owner instead of cutting through them.
     *
     * @param flight   the bee's flight
     * @param seed     the bee's seed
     * @param index    the bee's place in the swarm
     * @param tick     the server tick, fractional on the client
     * @param ownerX   the x of the owner's feet
     * @param ownerY   the y of the owner's feet
     * @param ownerZ   the z of the owner's feet
     * @param ownerYaw the owner's yaw in degrees
     * @param out      receives the x, y and z coordinates
     */
    public void fly(BeeFlight flight, long seed, int index, double tick,
                    double ownerX, double ownerY, double ownerZ, double ownerYaw, double[] out) {
        List<BeeWaypoint> waypoints = flight.getWaypoints();
        int next = 0;
        while (next < waypoints.size() && waypoints.get(next).getTick() <= tick) {
            next++;
        }

        BeeWaypoint from = waypoints.get(Math.max(next - 1, 0));
        BeeWaypoint to = waypoints.get(Math.min(next, waypoints.size() - 1));
        locate(to, seed, index, tick, ownerX, ownerY, ownerZ, ownerYaw, out);
        if (from == to) return;

        double toX = out[0];
        double toY = out[1];
        double toZ = out[2];
        locate(from, seed, index, tick, ownerX, ownerY, ownerZ, ownerYaw, out);
        double fromX = out[0];
        double fromY = out[1];
        double fromZ = out[2];

        double progress = (tick - from.getTick()) / (to.getTick() - from.getTick());
        double eased = progress * progress * (3 - 2 * progress);
        double dx = toX - fromX;
        double dy = toY - fromY;
        double dz = toZ - fromZ;
        double arc = StrictMath.min(MAX_ARC, ARC_PER_BLOCK * StrictMath.sqrt(dx * dx + dy * dy + dz * dz))
                * StrictMath.sin(Math.PI * progress);

        if (movesWithOwner(from) && movesWithOwner(to)) {
            double fromAngle = StrictMath.atan2(fromZ - ownerZ, fromX - ownerX);
            double turn = StrictMath.atan2(toZ - ownerZ, toX - ownerX) - fromAngle;
            if (turn > Math.PI) {
                turn -= 2 * Math.PI;
            } else if (turn < -Math.PI) {
                turn += 2 * Math.PI;
            }
            double fromRadius = StrictMath.hypot(fromX - ownerX, fromZ - ownerZ);
            double toRadius = StrictMath.hypot(toX - ownerX, toZ - ownerZ);
            double radius = fromRadius + (toRadius - fromRadius) * eased;
            double angle = fromAngle + turn * eased;

            out[0] = ownerX + radius * StrictMath.cos(angle);
            out[2] = ownerZ + radius * StrictMath.sin(angle);
        } else {
            out[0] = fromX + dx * eased;
            out[2] = fromZ + dz * eased;
        }
        out[1] = fromY + dy * eased + arc;
    }

    /**
     * @param flight the bee's flight
     * @param tick   the server tick, fractional on the client
     * @return how many degrees per tick the bee turns about itself: it spins while it stays in its
     * hive slot, speeding up and slowing down smoothly, and does not otherwise
     */
    public double spinSpeed(BeeFlight flight, double tick) {
        List<BeeWaypoint> waypoints = flight.getWaypoints();
        for (int next = 1; next < waypoints.size(); next++) {
            BeeWaypoint from = waypoints.get(next - 1);
            BeeWaypoint to = waypoints.get(next);
            if (tick < from.getTick() || tick >= to.getTick()) continue;
            if (from.getAnchor() != BeeWaypoint.Anchor.HIVE || to.getAnchor() != BeeWaypoint.Anchor.HIVE) {
                return 0;
            }

            double progress = (tick - from.getTick()) / (to.getTick() - from.getTick());
            return SPIN_SPEED * StrictMath.sin(Math.PI * progress);
        }
        return 0;
    }

    /**
     * Writes where a waypoint is at the given tick, in world coordinates.
     */
    private void locate(BeeWaypoint waypoint, long seed, int index, double tick,
                        double ownerX, double ownerY, double ownerZ, double ownerYaw, double[] out) {
        BeeWaypoint.Anchor anchor = waypoint.getAnchor();
        if (anchor == BeeWaypoint.Anchor.FOLLOW) {
            follow(seed, index, tick, out);
        } else if (anchor == BeeWaypoint.Anchor.BAG) {
            bag(seed, ownerYaw, out);
        } else {
            double[] point = waypoint.getPoint();
            out[0] = point[0];
            out[1] = point[1];
            out[2] = point[2];
            return;
        }
        out[0] += ownerX;
        out[1] += ownerY;
        out[2] += ownerZ;
    }

    private boolean movesWithOwner(BeeWaypoint waypoint) {
        return waypoint.getAnchor() == BeeWaypoint.Anchor.FOLLOW || waypoint.getAnchor() == BeeWaypoint.Anchor.BAG;
    }

    /**
     * Smooth back-and-forth along one axis, with amplitude, period and phase drawn from the seed.
     */
    private double drift(long seed, int axis, double maxAmplitude, double tick) {
        long channel = 1 + axis * 3L;
        double amplitude = maxAmplitude * (0.5 + 0.5 * BeeRandom.unit(seed, channel));
        double period = MIN_DRIFT_PERIOD
                + (MAX_DRIFT_PERIOD - MIN_DRIFT_PERIOD) * BeeRandom.unit(seed, channel + 1);
        double phase = 2 * Math.PI * BeeRandom.unit(seed, channel + 2);
        return amplitude * StrictMath.sin(2 * Math.PI * tick / period + phase);
    }

}
