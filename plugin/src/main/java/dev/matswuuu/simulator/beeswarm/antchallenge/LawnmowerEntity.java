package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.fakeentity.FakeEntityAPI;
import dev.matswuuu.fakeentity.entity.SimpleFakeLivingEntity;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.LawnmowerDefinition;
import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import dev.matswuuu.simulator.util.ModelDisplayUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.UUID;

/**
 * A lawnmower driving out of a door of the ant challenge, straight across the field. Only the player
 * whose challenge it is can see it. It has no health bar: it cannot be fought, only dodged.
 */
class LawnmowerEntity extends SimpleFakeLivingEntity {

    /**
     * Half the width of a player's bounding box.
     */
    private static final double PLAYER_HALF_WIDTH = 0.3;
    private static final double PLAYER_HEIGHT = 1.8;

    private final AntDoor door;
    /** Half the size of the lawnmower across the way it drives. */
    private final double halfWidth;
    /** Half the size of the lawnmower along the way it drives. */
    private final double halfLength;
    private final double height;
    /** Blocks driven per tick. */
    private final double speed;
    private double driven;

    /**
     * @param speed blocks per tick
     */
    LawnmowerEntity(FakeEntityAPI api, LawnmowerDefinition definition, AntDoor door, UUID ownerId, double speed) {
        super(api, BaseMobDefinition.requireType(definition.getEntityTypeId()), door.start());
        this.door = door;
        this.halfWidth = definition.getWidth() / 2;
        this.halfLength = definition.getLength() / 2;
        this.height = definition.getHeight();
        this.speed = speed;

        setVisibility(player -> ownerId.equals(player.getUniqueId()));
        setSilent(true);
        setNoAI(true);
        setDimensions((float) definition.getWidth(), (float) definition.getHeight());
        setHeadYaw(door.start().getYaw());
        ModelDisplayUtils.applyModel(this, definition.getModelDisplay());
    }

    /**
     * Drives the lawnmower on by a tick.
     *
     * @return whether it has crossed the field and is done
     */
    boolean drive() {
        driven = Math.min(door.distance(), driven + speed);
        Vector offset = door.direction().clone().multiply(driven);
        setLocation(door.start().clone().add(offset));
        return driven >= door.distance();
    }

    /**
     * @return whether the lawnmower overlaps the player's bounding box
     */
    boolean intersects(Player player) {
        Location location = getLocation();
        Location playerLocation = player.getLocation();
        if (!location.getWorld().equals(playerLocation.getWorld())) return false;

        Vector direction = door.direction();
        // The doors face along an axis, so the lawnmower's box is aligned with the world's.
        double halfX = direction.getX() != 0 ? halfLength : halfWidth;
        double halfZ = direction.getZ() != 0 ? halfLength : halfWidth;
        return Math.abs(playerLocation.getX() - location.getX()) < halfX + PLAYER_HALF_WIDTH
                && Math.abs(playerLocation.getZ() - location.getZ()) < halfZ + PLAYER_HALF_WIDTH
                && playerLocation.getY() < location.getY() + height
                && playerLocation.getY() + PLAYER_HEIGHT > location.getY();
    }

}
