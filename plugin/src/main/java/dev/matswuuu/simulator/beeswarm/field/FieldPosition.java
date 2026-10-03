package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.util.V3;
import org.bukkit.Location;

/**
 * A block position, identified by world plus integer block coordinates.
 *
 * <p><b>This record exists because {@link V3} cannot be a map key.</b> {@code V3} deliberately has
 * no {@code equals}/{@code hashCode} — see its class comment — so a {@code Map<V3, ?>} would key
 * on identity and {@link FieldService} would answer "no such flower" for a block it had just
 * registered. The monolith had the same problem and answered it with a
 * {@code LocationKey(int worldHash, long blockKey)} record over {@code Location}; this is that
 * record, with the world <em>id</em> instead of its hash so a flower block stays readable in a
 * stack trace.
 *
 * <h2>{@code world} is a {@code SimulatorWorld} id, and there is one convention</h2>
 *
 * <p>The world component is {@link dev.matswuuu.simulator.world.SimulatorWorld#getId()} — the
 * identity the platform's own {@code SimulatorWorldService} keys its world map by, and the identity
 * {@code configs/field.yml} already declares as {@code world: 'apiary'}. It is <b>not</b> a Bukkit
 * {@link org.bukkit.World#getName() world name}, and it is not derived from a Bukkit location
 * anywhere.
 *
 * <p>This was not always so, and the change is worth recording because it was a live defect rather
 * than a latent one. A location used to become a position by asking its world for
 * {@code getName()}, while every configured field declared its world as the platform id — two
 * {@code String}s, same type, no throw, and {@link FieldService#getFlowerBlock(Location)} therefore
 * answered {@code null} for every block of every field. {@link #inWorld(String, Location)} is the
 * translation that replaced that read, it takes the id as an argument rather than deriving it, and
 * there is deliberately no {@code of(Location)} left for a future caller to reach for.
 *
 * <p>See {@link WorldIds} for where the Bukkit world becomes an id.
 *
 * <p>An empty {@link #world()} is the sentinel for "not placed in a world".
 * {@link FlowerBlock#forTesting} blocks carry one, and {@link FlowerBlock#getLocation} refuses
 * them rather than handing back null.
 *
 * @see WorldIds the Bukkit-world-to-id translation, and the reason {@link #inWorld} takes an id
 */
public record FieldPosition(String world, int x, int y, int z) {

    /** A position with no world. Only {@link FlowerBlock#forTesting} produces one. */
    public static FieldPosition detached(V3 position) {
        return new FieldPosition("", blockCoordinate(position.getX()),
                blockCoordinate(position.getY()), blockCoordinate(position.getZ()));
    }

    /**
     * The block a Bukkit {@link Location} names, <b>in the world {@code worldId}</b>.
     *
     * <p>{@link Location#getBlockX()} and friends floor, and so does this — a flower at
     * {@code 0.5, 64.9, -0.2} is block {@code (0, 64, -1)}, the same answer the monolith's
     * {@code Location.toBlockKey()} gave.
     *
     * <p><b>{@code worldId} is a parameter, not a read.</b> This method used to be
     * {@code of(Location)} and to ask {@code location.getWorld().getName()}, which put a second,
     * incompatible notion of "the world" into this field's key space. Now the caller decides — and
     * the only thing a caller can pass is what {@link WorldIds} produced, because that is the one
     * translation in the repository. A {@code null} id, a null location, or a location with no world
     * is all the same answer: {@code null}, so an air block or a world the platform does not manage
     * reads as "no field here" rather than throwing.
     *
     * @param worldId the {@link dev.matswuuu.simulator.world.SimulatorWorld} id of the world
     *                {@code location} is in — {@link WorldIds#idOf}
     */
    public static FieldPosition inWorld(String worldId, Location location) {
        if (worldId == null || location == null || location.getWorld() == null) {
            return null;
        }
        return new FieldPosition(worldId, location.getBlockX(), location.getBlockY(),
                location.getBlockZ());
    }

    private static int blockCoordinate(double coordinate) {
        return (int) Math.floor(coordinate);
    }

}