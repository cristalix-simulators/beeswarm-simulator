package dev.matswuuu.simulator.beeswarm.util;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;
import dev.matswuuu.simulator.beeswarm.util.V3;

import java.util.Objects;

/**
 * Where a player is, in the one shape a comparison needs: a Bukkit world <em>name</em> and three
 * doubles.
 *
 * <p>The monolith's flame and bubble services both reached for
 * {@code gamePlayer.getPlayer().getLocation()} — a live {@code org.bukkit.Location} — to ask two
 * questions of a player standing near a spawned flame or bubble: <em>is this the same world</em>,
 * and <em>are we within two blocks squared</em>. Neither question can be asked from
 * {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer} without going through Bukkit, and
 * both live inside a scheduled sweep.
 *
 * <h2>Why a new type rather than {@code V3}</h2>
 *
 * <p>{@link V3} is deliberately not a value type — it has no {@code equals}/{@code hashCode}, see
 * its own class comment — and it carries no world at all, so it cannot answer the first question.
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} carries a world name but floors to
 * block coordinates, and the monolith measured against the player's <em>exact</em> position: at
 * {@code (0.9, 64, 0)} a player is inside a flower's block and distance squared is {@code 0.81}
 * rather than {@code 1}. Flooring would have moved that boundary.
 *
 * <p><b>The world is a Bukkit world name, not a {@code SimulatorWorld} id.</b> That is the same
 * convention {@link FieldPosition} documents and the same mismatch slice 35 recorded: a flame's
 * {@code FieldPosition.world} is {@code World#getName()}, so comparing against anything else would
 * compare two strings that are only sometimes equal. See {@link FieldPosition}.
 *
 * <p>It is a record, so it has {@code equals} — a seam of this shape is asserted in tests and
 * identity equality would make those assertions vacuous.
 *
 * @see PlayerPositions for the seam that produces one
 */
public record PlayerPosition(String world, double x, double y, double z) {

    /**
     * A position in no known world. <b>Never equal to a position in a real world</b>, because
     * {@link #sameWorldAs(String)} compares with {@link String#equals}, and this project has been
     * bitten by the two-conventions hazard slice 35 recorded: a future slice that makes a
     * {@code SimulatorWorld} id and a Bukkit world name the same string would turn this into a
     * silent match.
     */
    public static PlayerPosition detached(double x, double y, double z) {
        return new PlayerPosition("", x, y, z);
    }

    public PlayerPosition {
        Objects.requireNonNull(world, "world");
    }

    /**
     * Whether this position is in the world named {@code other}.
     *
     * <p>A {@code null} argument is {@code false} rather than a throw: the monolith's guard was
     * {@code !playerLocation.getWorld().equals(flameLocation.getWorld())}, and
     * {@code FieldPosition.world} can only be empty for a {@code forTesting} block. Answering
     * "no" puts the caller on the drop path, which is the safe answer, where a throw would take the
     * whole sweep down inside {@link SafeScheduler}.
     */
    public boolean sameWorldAs(String other) {
        return other != null && world.equals(other);
    }

    /**
     * Distance squared to a block position, exactly as Bukkit's
     * {@code Location.distanceSquared(Location)} computes it.
     *
     * <p>No world check here — the caller must have already established one, because Bukkit's own
     * {@code distanceSquared} throws {@code IllegalArgumentException} across worlds and the
     * monolith's guard existed to avoid that. {@link #distanceSquaredTo(double, double, double)}
     * is the arithmetic the caller wants once it has one.
     */
    public double distanceSquaredTo(double otherX, double otherY, double otherZ) {
        double dx = x - otherX;
        double dy = y - otherY;
        double dz = z - otherZ;
        return dx * dx + dy * dy + dz * dz;
    }

    /** Convenience for a {@link FieldPosition}. */
    public double distanceSquaredTo(FieldPosition position) {
        return distanceSquaredTo(position.x(), position.y(), position.z());
    }
}
