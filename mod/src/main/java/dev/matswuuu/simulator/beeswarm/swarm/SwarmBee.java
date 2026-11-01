package dev.matswuuu.simulator.beeswarm.swarm;

import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import lombok.Getter;
import lombok.Setter;

/**
 * A bee of the player's swarm as the client draws it: a fake armor stand carrying the bee's model.
 *
 * <p>The armor stand eases horizontally towards the point {@link BeeMotion} gives instead of jumping
 * to it, so the swarm trails its owner rather than moving rigidly with them, while its height always
 * matches the owner's feet exactly. The easing is client-only: the
 * server answers with the exact point, and the two meet whenever the owner stands still.
 */
class SwarmBee {

    /**
     * Kept clear of the channels {@link BeeMotion} draws from.
     */
    private static final long LAG_CHANNEL = 64;
    private static final double MIN_LAG_SECONDS = 0.12;
    private static final double MAX_LAG_SECONDS = 0.3;
    private static final double TURN_LAG_SECONDS = 0.15;
    /**
     * Farther than this, the owner teleported, so easing would only drag the bee across the map.
     */
    private static final double SNAP_DISTANCE_SQUARED = 8 * 8;
    private static final double MIN_TURN_DISTANCE_SQUARED = 1.0E-8;

    @Getter
    private final SwarmBeeData data;
    private final double lagSeconds;
    @Getter
    @Setter
    private int index;

    private FakeEntityArmorStand entity;
    private double x;
    private double y;
    private double z;
    /**
     * Never wrapped, so the head does not spin round when it crosses ±180°.
     */
    private double yaw;

    SwarmBee(SwarmBeeData data, int index) {
        this.data = data;
        this.index = index;
        this.lagSeconds = MIN_LAG_SECONDS
                + (MAX_LAG_SECONDS - MIN_LAG_SECONDS) * BeeRandom.unit(data.getSeed(), LAG_CHANNEL);
    }

    boolean hasEntity() {
        return entity != null;
    }

    void attach(FakeEntityArmorStand entity, double x, double y, double z) {
        this.entity = entity;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * Forgets the armor stand without removing it, because it went away with its world.
     */
    void detach() {
        entity = null;
    }

    void remove() {
        if (entity != null) {
            entity.remove();
            entity = null;
        }
    }

    void moveTowards(double targetX, double targetY, double targetZ, double frameSeconds) {
        double previousX = x;
        double previousZ = z;

        // Height is never eased: bees stay level with the owner's feet even mid-jump.
        y = targetY;

        double dx = targetX - x;
        double dz = targetZ - z;
        if (dx * dx + dz * dz > SNAP_DISTANCE_SQUARED) {
            x = targetX;
            z = targetZ;
        } else {
            double progress = 1 - Math.exp(-frameSeconds / lagSeconds);
            x += dx * progress;
            z += dz * progress;
        }

        double movedX = x - previousX;
        double movedZ = z - previousZ;
        if (movedX * movedX + movedZ * movedZ > MIN_TURN_DISTANCE_SQUARED) {
            double targetYaw = Math.toDegrees(Math.atan2(-movedX, movedZ));
            double turn = ((targetYaw - yaw) % 360 + 540) % 360 - 180;
            yaw += turn * (1 - Math.exp(-frameSeconds / TURN_LAG_SECONDS));
        }

        entity.teleport(x, y, z);
        entity.setRotationYawHead((float) yaw);
    }

}
