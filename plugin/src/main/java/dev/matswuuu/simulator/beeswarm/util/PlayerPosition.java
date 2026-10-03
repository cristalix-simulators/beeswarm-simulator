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
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition} carries a world but floors to
 * block coordinates, and the monolith measured against the player's <em>exact</em> position: at
 * {@code (0.9, 64, 0)} a player is inside a flower's block and distance squared is {@code 0.81}
 * rather than {@code 1}. Flooring would have moved that boundary.
 *
 * <p><b>The world is a {@code SimulatorWorld} id — the same identity a {@code FieldPosition}
 * carries.</b> This record used to hold a Bukkit world name, which made it a second convention
 * against the tokens' ids, and the flame and bubble guards compared the two with
 * {@link String#equals}: a mismatch was refused and a match was collected, so the two conventions
 * differing meant <em>every</em> guard always refused. The composition root translates the player's
 * Bukkit world into an id where it builds one of these, and {@link FieldPosition} documents the one
 * convention. See {@link FieldPosition} and
 * {@link dev.matswuuu.simulator.beeswarm.field.WorldIds}.
 *
 * <p>It is a record, so it has {@code equals} — a seam of this shape is asserted in tests and
 * identity equality would make those assertions vacuous.
 *
 * @see PlayerPositions for the seam that produces one
 */
public record PlayerPosition(String world, double x, double y, double z) {

    /**
     * A position in no known world. <b>Never equal to a position in a real world</b>, because
     * {@link #sameWorldAs(String)} compares with {@link String#equals} and a {@link
     * dev.matswuuu.simulator.world.SimulatorWorld} id is never the empty string.
     *
     * <p>This held for two different reasons and the stronger one is now the only one. It first held
     * because the two world conventions could not be made equal — that was the hazard four slices
     * recorded and narrowed around, and it is resolved. It holds now because the empty string is not
     * a world id at all, which is a property of the sentinel rather than of the accident that a
     * second convention existed.
     */
    public static PlayerPosition detached(double x, double y, double z) {
        return new PlayerPosition("", x, y, z);
    }

    public PlayerPosition {
        Objects.requireNonNull(world, "world");
    }

    /**
     * Whether this position is in the world whose {@link
     * dev.matswuuu.simulator.world.SimulatorWorld} id is {@code other}.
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

    /**
     * The block this position sits in: the {@link FieldPosition} a flower lookup is keyed by, and
     * the monolith's {@code Location.toBlockKey()} reduced to a record.
     *
     * <p><b>An explicit method rather than a change to what this record holds.</b> The class comment
     * says this record deliberately keeps the player's <em>exact</em> coordinates and refuses to
     * floor, because the flame and bubble sweeps measure against them and at {@code (0.9, 64, 0)}
     * the distance squared is {@code 0.81} rather than {@code 1} — flooring would move that
     * boundary. Those two questions are different questions, so both are answers here and neither
     * changes the other: this one floors, {@link #distanceSquaredTo(double, double, double)} does
     * not.
     *
     * <p>{@link Math#floor} and not {@code (int)} truncation, so a player at {@code -0.5} is in block
     * {@code -1} and not {@code 0}. That is {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition}'s
     * own {@code blockCoordinate} — a private static this cannot call, because adding a factory to a
     * frozen package is a bigger change than adding a method to this record, and because both are
     * one {@code Math.floor}.
     *
     * <p><b>The world carries over verbatim</b>, which is the point of the whole type: the field map
     * is keyed by {@link FieldPosition}, so a conversion that lost or renamed the world would turn
     * every lookup into "no flower here". See the class comment's world paragraph.
     */
    public FieldPosition toBlockPosition() {
        return new FieldPosition(world, (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
    }
}
