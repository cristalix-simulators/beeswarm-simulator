package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * A block position, identified by world name plus integer block coordinates.
 *
 * <p><b>This record exists because {@link V3} cannot be a map key.</b> {@code V3} deliberately has
 * no {@code equals}/{@code hashCode} — see its class comment — so a {@code Map<V3, ?>} would key
 * on identity and {@link FieldService} would answer "no such flower" for a block it had just
 * registered. The monolith had the same problem and answered it with a
 * {@code LocationKey(int worldHash, long blockKey)} record over {@code Location}; this is that
 * record, with the world <em>name</em> instead of its hash so a flower block stays readable in a
 * stack trace.
 *
 * <p>An empty {@link #world()} is the sentinel for "not placed in a world".
 * {@link FlowerBlock#forTesting} blocks carry one, and {@link FlowerBlock#getLocation()} refuses
 * them rather than handing back null.
 */
public record FieldPosition(String world, int x, int y, int z) {

    /** A position with no world. Only {@link FlowerBlock#forTesting} produces one. */
    public static FieldPosition detached(V3 position) {
        return new FieldPosition("", blockCoordinate(position.getX()),
                blockCoordinate(position.getY()), blockCoordinate(position.getZ()));
    }

    /**
     * The block a Bukkit {@code Location} names.
     *
     * <p>{@link Location#getBlockX()} and friends floor, and so does this — a flower at
     * {@code 0.5, 64.9, -0.2} is block {@code (0, 64, -1)}, the same answer the monolith's
     * {@code Location.toBlockKey()} gave.
     *
     * @return {@code null} when {@code location} or its world is null, so an air block or a
     * location that was never resolved reads as "no field here" rather than throwing
     */
    public static FieldPosition of(Location location) {
        if (location == null) {
            return null;
        }
        World world = location.getWorld();
        if (world == null) {
            return null;
        }
        return new FieldPosition(world.getName(), location.getBlockX(), location.getBlockY(),
                location.getBlockZ());
    }

    private static int blockCoordinate(double coordinate) {
        return (int) Math.floor(coordinate);
    }

}
