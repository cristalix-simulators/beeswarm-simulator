package dev.matswuuu.simulator.beeswarm.swarm;

import dev.xdark.clientapi.entity.FakeEntity;
import dev.xdark.clientapi.entity.FakeEntityArmorStand;
import dev.xdark.clientapi.entity.FakeEntityLiving;
import dev.xdark.clientapi.entity.FakeEntityLivingBase;
import gg.cristalix.enginex.Enginex;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

/**
 * A bee of the player's swarm as the client draws it: a fake armor stand carrying the bee's model.
 *
 * <p>While following, the armor stand eases horizontally towards the point {@link BeeMotion} gives
 * instead of jumping to it, so the swarm trails its owner rather than moving rigidly with them,
 * while its height always matches the owner's feet exactly. The easing is client-only: the server
 * answers with the exact point, and the two meet whenever the owner stands still.
 *
 * <p>On a flight the armor stand is where the flight puts the bee, because the server acts the
 * moment the bee gets somewhere. Only the gap a new flight opens, to where the bee was drawn, closes
 * over a moment instead of making the bee jump. A bee attacking a mob faces the mob rather than
 * where it moves.
 *
 * <p>The model plays its own animation, except while the bee gathers pollen on a flower, when it
 * plays the bee's gather animation instead, and while it converts pollen in its hive slot, when it
 * plays the bee's conversion animation.
 */
class SwarmBee {

    private static final String ANIMATION_TAG = "animation";

    /**
     * Kept clear of the channels {@link BeeMotion} draws from.
     */
    private static final long LAG_CHANNEL = 64;
    private static final double MIN_LAG_SECONDS = 0.12;
    private static final double MAX_LAG_SECONDS = 0.3;
    private static final double TURN_LAG_SECONDS = 0.15;
    /**
     * How fast the gap a new flight opens closes: by a factor of e in this time.
     */
    private static final double CATCH_UP_SECONDS = 0.1;
    /**
     * Farther than this, the owner teleported, so easing would only drag the bee across the map.
     */
    private static final double SNAP_DISTANCE_SQUARED = 8 * 8;
    /**
     * Blocks per second a bee must move horizontally to turn towards where it moves. The drift of a
     * following bee peaks at about 2.4, and its heading turns all the way round with every loop of
     * the drift, so slower motion would keep the bee spinning on the spot.
     */
    private static final double MIN_TURN_SPEED = 3;
    /**
     * Degrees per second a bee turns towards where it moves at most. Easing alone turns it faster the
     * more it has left to turn, about 1200 a second for an about-face, so a bee setting off in a new
     * direction would whip round.
     */
    private static final double MAX_TURN_SPEED = 360;

    @Getter
    private final SwarmBeeData data;
    private final double lagSeconds;
    @Getter
    @Setter
    private int index;

    private FakeEntityLivingBase entity;
    private double x;
    private double y;
    private double z;
    /**
     * Kept within [-180°, 180°), so the float handed to the armor stand keeps its precision however
     * many times the bee turns.
     */
    private double yaw;
    /**
     * The flight the bee was last placed on, {@code null} while it follows.
     */
    private BeeFlight flight;
    /**
     * Where the armor stand is minus where the flight puts the bee.
     */
    private double gapX;
    private double gapY;
    private double gapZ;
    /**
     * The animation in the armor stand's NBT, {@code null} if it has none.
     */
    private String animation;

    SwarmBee(SwarmBeeData data, int index) {
        this.data = data;
        this.index = index;
        this.lagSeconds = MIN_LAG_SECONDS
                + (MAX_LAG_SECONDS - MIN_LAG_SECONDS) * BeeRandom.unit(data.getSeed(), LAG_CHANNEL);
    }

    boolean hasEntity() {
        return entity != null;
    }

    /**
     * Where the armor stand was last placed, meaningful only {@link #hasEntity() with one}.
     */
    double getX() {
        return x;
    }

    double getY() {
        return y;
    }

    double getZ() {
        return z;
    }

    /**
     * @param entity a new armor stand, spawned playing the model's own animation
     */
    void attach(FakeEntityLivingBase entity, double x, double y, double z) {
        this.entity = entity;
        this.x = x;
        this.y = y;
        this.z = z;
        this.animation = data.getModelDisplay().getAnimation();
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
        flight = null;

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

        place(previousX, previousZ, frameSeconds);
    }

    /**
     * @param flight the flight the target comes from, told apart from the last one by identity
     * @param faceAt the x and z the bee turns to face, as the mob it attacks, or {@code null} to
     *               turn towards where it moves
     */
    void fly(BeeFlight flight, double targetX, double targetY, double targetZ, double frameSeconds, double[] faceAt) {
        double previousX = x;
        double previousZ = z;

        if (flight != this.flight) {
            this.flight = flight;
            gapX = x - targetX;
            gapY = y - targetY;
            gapZ = z - targetZ;
            if (gapX * gapX + gapY * gapY + gapZ * gapZ > SNAP_DISTANCE_SQUARED) {
                gapX = 0;
                gapY = 0;
                gapZ = 0;
            }
        } else {
            double decay = Math.exp(-frameSeconds / CATCH_UP_SECONDS);
            gapX *= decay;
            gapY *= decay;
            gapZ *= decay;
        }

        x = targetX + gapX;
        y = targetY + gapY;
        z = targetZ + gapZ;
        if (faceAt == null) {
            place(previousX, previousZ, frameSeconds);
        } else {
            face(faceAt[0], faceAt[1], frameSeconds);
        }
    }

    /**
     * Turns the bee towards the point and moves the armor stand.
     */
    private void face(double faceX, double faceZ, double frameSeconds) {
        double dx = faceX - x;
        double dz = faceZ - z;
        if (frameSeconds > 0 && dx * dx + dz * dz > 1.0E-6) {
            turnTowards(Math.toDegrees(Math.atan2(-dx, dz)), frameSeconds);
        }
        apply();
    }

    /**
     * Plays the gather animation while the bee gathers pollen, the conversion animation while it
     * converts pollen in its hive slot and the attack animation while it attacks a mob, if it has
     * them, and the model's own animation otherwise. The NBT is only written when the animation
     * changes.
     *
     * @param gathering  whether the bee is gathering, see {@link BeeFlight#isGathering}
     * @param converting whether the bee is converting, see {@link BeeFlight#isConverting}
     * @param attacking  whether the bee is attacking, see {@link BeeFlight#isAttacking}
     */
    void animate(boolean gathering, boolean converting, boolean attacking) {
        String gatherAnimation = data.getGatherAnimation();
        String conversionAnimation = data.getConversionAnimation();
        String attackAnimation = data.getAttackAnimation();
        String next;
        if (gathering && gatherAnimation != null) {
            next = gatherAnimation;
        } else if (converting && conversionAnimation != null) {
            next = conversionAnimation;
        } else if (attacking && attackAnimation != null) {
            next = attackAnimation;
        } else {
            next = data.getModelDisplay().getAnimation();
        }
        if (Objects.equals(next, animation)) return;

        animation = next;
        entity.updateCustomNbt(nbt -> {
            if (next == null) {
                nbt.remove(ANIMATION_TAG);
            } else {
                nbt.put(ANIMATION_TAG, next);
            }
        });
    }

    /**
     * Turns the bee towards where it moved and moves the armor stand.
     */
    private void place(double previousX, double previousZ, double frameSeconds) {
        if (frameSeconds > 0) {
            double movedX = x - previousX;
            double movedZ = z - previousZ;
            double minDistance = MIN_TURN_SPEED * frameSeconds;
            if (movedX * movedX + movedZ * movedZ > minDistance * minDistance) {
                turnTowards(Math.toDegrees(Math.atan2(-movedX, movedZ)), frameSeconds);
            }
        }
        apply();
    }

    /**
     * Eases the yaw towards the target yaw, the short way round and no faster than
     * {@link #MAX_TURN_SPEED}.
     */
    private void turnTowards(double targetYaw, double frameSeconds) {
        double turn = ((targetYaw - yaw) % 360 + 540) % 360 - 180;
        double eased = turn * (1 - Math.exp(-frameSeconds / TURN_LAG_SECONDS));
        double maxTurn = MAX_TURN_SPEED * frameSeconds;
        yaw += Math.max(-maxTurn, Math.min(maxTurn, eased));
    }

    /**
     * Moves the armor stand to where the bee is, facing its yaw.
     */
    private void apply() {
        yaw = ((yaw % 360) + 540) % 360 - 180;
        float drawnYaw = (float) yaw;

        // The model turns with the armor stand's body, and only its Head bone with the head yaw. The
        // stand copies its body yaw from its own yaw once a tick and draws the body turning from the
        // previous body yaw, so every one of them is set: with the head yaw alone, the body swung back
        // to the stand's spawn yaw on every frame of the tick, and the bee jerked.
        entity.setYaw(drawnYaw);
        entity.teleport(x, y, z);
        entity.setPrevRenderYawOffset(drawnYaw);
        entity.setRenderYawOffset(drawnYaw);
        entity.setPrevRotationYawHead(drawnYaw);
        entity.setRotationYawHead(drawnYaw);
    }

}
