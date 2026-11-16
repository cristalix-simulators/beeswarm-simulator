package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import lombok.Getter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * One pulse {@link PulseRenderer} draws: a glowing orb that hops in arcs from its start to the bees of
 * its route, one hop every {@code hopMillis}, leaving a fading trail and a ring flash at every bee it
 * reaches. It fades out at the last bee.
 *
 * <p>Each hop aims at where its bee is drawn this frame, so the orb follows the bee as it moves, and
 * lands where the bee was drawn when it arrives. A hop to a bee that is not drawn stays where the
 * pulse is. Render thread only.
 */
class Pulse {

    /**
     * How high above a bee's feet the orb hits it.
     */
    private static final double BEE_CENTER_HEIGHT = 0.5;
    /**
     * How high the middle of a hop arcs above the straight line between its ends, in blocks.
     */
    private static final double HOP_ARC_HEIGHT = 0.6;
    static final long TRAIL_MILLIS = 220;
    /**
     * How far apart trail points are, squared, in blocks.
     */
    private static final double TRAIL_SPACING_SQUARED = 0.12 * 0.12;
    static final long FLASH_MILLIS = 450;
    static final long FADE_MILLIS = 300;

    @Getter
    private final float red;
    @Getter
    private final float green;
    @Getter
    private final float blue;
    private final int[] slotIds;
    private final long hopMillis;
    private final long startTime;

    /**
     * Where the current hop started.
     */
    private final double[] hopStart = new double[3];
    /**
     * Where the current hop aims, last time its bee was found.
     */
    private final double[] hopTarget = new double[3];
    @Getter
    private final double[] head = new double[3];
    private final double[] beePosition = new double[3];
    private int hop = -1;

    /**
     * Newest first.
     */
    @Getter
    private final Deque<TrailPoint> trail = new ArrayDeque<>();
    @Getter
    private final List<Flash> flashes = new ArrayList<>();
    /**
     * How bright the orb is, from 0 to 1, as it fades out after the last hop.
     */
    @Getter
    private double brightness = 1;

    Pulse(float red, float green, float blue, double[] from, int[] slotIds, long hopMillis, long startTime) {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.slotIds = slotIds;
        this.hopMillis = Math.max(1, hopMillis);
        this.startTime = startTime;
        System.arraycopy(from, 0, hopStart, 0, 3);
        System.arraycopy(from, 0, hopTarget, 0, 3);
        System.arraycopy(from, 0, head, 0, 3);
    }

    /**
     * Moves the orb to where it is at the time.
     */
    void update(BeeSwarmService beeSwarmService, long now) {
        long elapsed = Math.max(0, now - startTime);
        int currentHop = (int) Math.min(slotIds.length, elapsed / hopMillis);

        // Every hop finished since the last frame lands, even several of them after a hitch.
        while (hop < currentHop) {
            if (hop >= 0) {
                land(now);
            }
            hop++;
            if (hop < slotIds.length) {
                aim(beeSwarmService, slotIds[hop]);
            }
        }

        if (hop >= slotIds.length) {
            System.arraycopy(hopStart, 0, head, 0, 3);
            long faded = elapsed - slotIds.length * hopMillis;
            brightness = Math.max(0, 1 - faded / (double) FADE_MILLIS);
        } else {
            aim(beeSwarmService, slotIds[hop]);
            double progress = (elapsed - hop * hopMillis) / (double) hopMillis;
            double eased = (1 - Math.cos(Math.PI * progress)) / 2;
            double arc = Math.sin(Math.PI * progress) * HOP_ARC_HEIGHT;
            for (int axis = 0; axis < 3; axis++) {
                head[axis] = hopStart[axis] + (hopTarget[axis] - hopStart[axis]) * eased;
            }
            head[1] += arc;
        }

        // Trail points are dropped a fixed distance apart, so each one stays put in the world, like
        // a particle, instead of the squares sliding along as the head moves.
        if (brightness > 0 && (trail.isEmpty() || trail.peekFirst().distanceSquared(head) >= TRAIL_SPACING_SQUARED)) {
            trail.addFirst(new TrailPoint(head[0], head[1], head[2], now));
        }
        while (!trail.isEmpty() && now - trail.peekLast().getTime() > TRAIL_MILLIS) {
            trail.removeLast();
        }

        Iterator<Flash> iterator = flashes.iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().getTime() > FLASH_MILLIS) {
                iterator.remove();
            }
        }
    }

    private void aim(BeeSwarmService beeSwarmService, int slotId) {
        if (beeSwarmService.getBeePosition(slotId, beePosition)) {
            hopTarget[0] = beePosition[0];
            hopTarget[1] = beePosition[1] + BEE_CENTER_HEIGHT;
            hopTarget[2] = beePosition[2];
        }
    }

    /**
     * Ends the current hop at its bee, where the next one starts.
     */
    private void land(long now) {
        System.arraycopy(hopTarget, 0, hopStart, 0, 3);
        flashes.add(new Flash(hopTarget[0], hopTarget[1], hopTarget[2], now));
    }

    boolean isFinished() {
        return hop >= slotIds.length && brightness <= 0 && trail.isEmpty() && flashes.isEmpty();
    }

    @Getter
    static class TrailPoint {

        private final double x;
        private final double y;
        private final double z;
        private final long time;

        TrailPoint(double x, double y, double z, long time) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.time = time;
        }

        double distanceSquared(double[] point) {
            double dx = point[0] - x;
            double dy = point[1] - y;
            double dz = point[2] - z;
            return dx * dx + dy * dy + dz * dz;
        }

    }

    /**
     * A ring flash where the pulse hit a bee.
     */
    @Getter
    static class Flash {

        private final double x;
        private final double y;
        private final double z;
        private final long time;

        Flash(double x, double y, double z, long time) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.time = time;
        }

    }

}
