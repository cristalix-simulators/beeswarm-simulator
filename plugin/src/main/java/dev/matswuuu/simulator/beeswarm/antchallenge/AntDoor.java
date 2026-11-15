package dev.matswuuu.simulator.beeswarm.antchallenge;

import dev.matswuuu.simulator.beeswarm.antchallenge.config.AntDoorDefinition;
import dev.matswuuu.simulator.beeswarm.antchallenge.config.LawnmowerDefinition;
import dev.matswuuu.world.zone.WorldZone;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.util.Vector;

import java.util.List;

/**
 * A door of the ant challenge resolved against the map: the blocks that blink, and the straight way
 * its lawnmower drives, from the door's center at the height of the field's floor until it has
 * crossed the whole field.
 *
 * @param blocks    the solid blocks of the door, which blink while it warns
 * @param start     where the lawnmower appears, facing the way it drives
 * @param direction a unit vector along the way the lawnmower drives
 * @param distance  how far the lawnmower drives before it is gone, in blocks
 */
record AntDoor(AntDoorDefinition definition,
               List<Block> blocks,
               Location start,
               Vector direction,
                 double distance) {

    /**
     * How far past the far edge of the field, in blocks, the lawnmower drives before it is gone.
     */
    private static final double END_MARGIN = 1;

    /**
     * @param floorY the height the field's flowers grow at, which the lawnmower drives along
     * @throws IllegalStateException if the field does not lie the way the lawnmower drives out of the
     *                               door
     */
    static AntDoor resolve(AntDoorDefinition definition,
                           WorldZone doorZone,
                           WorldZone fieldZone,
                           int floorY,
                           LawnmowerDefinition lawnmower) {
        List<Block> blocks = doorZone.getBlocks().stream()
                .filter(block -> block.getType() != Material.AIR)
                .toList();

        BlockFace face = definition.getDirection();
        Vector direction = new Vector(face.getModX(), 0, face.getModZ());
        Location center = doorZone.getCenter();
        Location fieldMin = fieldZone.getMin();
        Location fieldMax = fieldZone.getMax();
        Location start = new Location(fieldZone.getWorld(), center.getX(), floorY, center.getZ());
        start.setDirection(direction);

        double farEdge = switch (face) {
            case NORTH -> start.getZ() - fieldMin.getZ();
            case SOUTH -> fieldMax.getZ() - start.getZ();
            case WEST -> start.getX() - fieldMin.getX();
            case EAST -> fieldMax.getX() - start.getX();
            default -> throw new IllegalStateException(
                    "Door direction must be NORTH, SOUTH, EAST or WEST. zone=%s".formatted(definition.getZone()));
        };
        if (farEdge <= 0) {
            throw new IllegalStateException("The field does not lie %s of the door. zone=%s"
                    .formatted(face, definition.getZone()));
        }

        double distance = farEdge + lawnmower.getLength() / 2 + END_MARGIN;
        return new AntDoor(definition, blocks, start, direction, distance);
    }

}
