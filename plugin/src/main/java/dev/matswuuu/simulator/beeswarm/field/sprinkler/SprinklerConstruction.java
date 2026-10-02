package dev.matswuuu.simulator.beeswarm.field.sprinkler;

import dev.matswuuu.simulator.beeswarm.field.FieldPosition;

import java.util.Objects;

/**
 * One placed sprinkler: the block it stands on. The monolith's
 * {@code dev.matswuuu.beeswarm.data.world.construction.sprinkler.SprinklerConstruction}, which was a
 * {@code WorldConstruction} carrying a Bukkit {@code Location} and the owner's UUID.
 *
 * <h2>It holds a {@link FieldPosition}, not a {@code Location}, and that is how this slice handles
 * the world-identity mismatch</h2>
 *
 * <p>Slice 35 recorded an unreconciled disagreement between two {@code String}s that both mean "the
 * world": {@code BssToken.worldId} is {@code SimulatorWorld::getId}, while
 * {@code FieldPosition.world} is {@code World.getName()}. Nothing throws when they are confused —
 * they are both strings — and a sprinkler is exactly the shape that hits it, because the monolith's
 * constructor took a {@code Location} and its consumers wanted a {@code Location} back.
 *
 * <p><b>This class removes the conversion rather than resolving it.</b> A construction here is
 * <em>only ever</em> a block position, so nothing downstream of
 * {@link SprinklerService#place} needs a world object at all:
 *
 * <ul>
 *   <li>the watering sweep looks each candidate block up in {@code FieldService}, whose map is keyed
 *       by {@code FieldPosition} — {@link dev.matswuuu.simulator.beeswarm.field.FieldService#getFlowerBlock(FieldPosition)}
 *       exists for exactly this and was added with it;</li>
 *   <li>the too-close test is {@link #isTooCloseTo(String, double, double, double)}, pure
 *       arithmetic with the world as a name;</li>
 *   <li>the count cap and the eviction are list operations.</li>
 * </ul>
 *
 * <p>And the value is <em>derived from Bukkit rather than translated into it</em>: the placement
 * path starts at the player's Bukkit {@code Location}, floors it into a {@code FieldPosition} via
 * {@link dev.matswuuu.simulator.beeswarm.field.FieldPosition#of}, and never reads a
 * {@code SimulatorWorld} at all. So {@code SimulatorWorld::getId} is not converted into a Bukkit
 * world name here, and no convention is chosen between them. <b>That is a narrowing, not a
 * unification</b> — the mismatch is untouched and still latent for the structure boxes and for
 * anything else that must turn a world <em>identity</em> into a {@code Location}. This class's
 * javadoc is not the place that question gets answered.
 *
 * <p><b>Every world argument below is a Bukkit world name</b>, i.e. {@code FieldPosition.world()}'s
 * own convention, and the parameter is a {@code String} rather than a {@code World} so that this
 * class stays unit-testable without a server. Passing a {@code SimulatorWorld::getId} here would be
 * the mismatch, and it would be invisible: both are strings.
 *
 * <h2>{@code ownerId} is gone, and that is a narrowing with a reason</h2>
 *
 * <p>The monolith's construction carried the owner's UUID because {@code ConstructionRemovedEvent}
 * was a <em>global</em> event and {@code ConstructionRemovedSprinklerListener} had to go looking
 * through the owner's items for the one holding it. Here a construction is added by
 * {@link SprinklerService#place} to exactly one
 * {@link dev.matswuuu.simulator.beeswarm.item.sprinkler.BssSprinkler} and removed from exactly that
 * same one, so the owner is the receiver and a UUID field would be a second source for something the
 * caller already knows. A field nothing reads is the lie {@link dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule} exists to prevent, in a
 * smaller package.
 *
 * <h2>{@link #isTooCloseTo} measures from {@code (x - 0.5, y, z - 0.5)}, and that is not an
 * accident</h2>
 *
 * <p>The monolith built a construction's {@code Location} as
 * {@code flowerBlock.getLocation().clone().subtract(0.5, 0, 0.5)} and compared it with
 * {@code Location.distanceSquared}. In <em>this</em> repository {@code FlowerBlock.getLocation()} is
 * {@code new Location(world, x, y, z)} built from the block's own {@code FieldPosition}, so the
 * monolith's construction point is {@code (x - 0.5, y, z - 0.5)} — and that is the point this class
 * measures from, so the 49-block threshold means what it meant there.
 */
public final class SprinklerConstruction {

    /**
     * The squared distance below which a second placement is refused, verbatim from the monolith's
     * {@code GamePlayerPlaceSprinklerConstructionDistanceEventListener}: {@code distanceSquared(…)
     * < 49}. 49 is {@code 7²}, so the rule reads "no second sprinkler within seven blocks".
     *
     * <p>{@code <} rather than {@code <=}, as the monolith had it: a sprinkler exactly seven blocks
     * away was allowed.
     */
    public static final double MIN_DISTANCE_SQUARED = 49.0;

    private final FieldPosition position;

    public SprinklerConstruction(FieldPosition position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    /**
     * The flower block this sprinkler stands on — the monolith's
     * {@code SprinklerConstruction.getLocation()}'s <em>block</em>, which is the only part of it the
     * server ever acted on.
     *
     * <p>The sub-block centre the monolith stored was for the client particle, and it cancels out
     * of the watering disc: {@code Location.getBlockX()} floors, and the disc is built from integer
     * offsets around this position either way. {@link SprinklerService} says the rest.
     */
    public FieldPosition getPosition() {
        return position;
    }

    /**
     * Whether this construction is within {@link #MIN_DISTANCE_SQUARED} of {@code (x, y, z)} in
     * {@code world}.
     *
     * <p>The world guard comes first and short-circuits, which is the monolith's
     * {@code location.getWorld().equals(world) && distanceSquared(…) < 49}: two worlds'
     * coordinates are not a distance, and treating them as one would produce a number.
     *
     * @param world a Bukkit world <b>name</b> — {@link FieldPosition#world()}'s convention, not a
     *              {@code SimulatorWorld} id. A null or mismatched world is "not too close".
     */
    public boolean isTooCloseTo(String world, double x, double y, double z) {
        if (world == null || !world.equals(position.world())) {
            return false;
        }
        double dx = position.x() - 0.5 - x;
        double dy = position.y() - y;
        double dz = position.z() - 0.5 - z;
        return dx * dx + dy * dy + dz * dz < MIN_DISTANCE_SQUARED;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof SprinklerConstruction construction
                && construction.position.equals(position);
    }

    @Override
    public int hashCode() {
        return position.hashCode();
    }

    @Override
    public String toString() {
        return "SprinklerConstruction[" + position + "]";
    }

}