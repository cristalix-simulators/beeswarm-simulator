package dev.matswuuu.simulator.beeswarm.swarm;

import org.bukkit.Location;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The bees of one swarm, in order, and how each of them flies, whoever the swarm belongs to. Where
 * the roster comes from is up to the subclass, see {@link #setBees}.
 */
public abstract class AbstractBeeSwarm {

    /**
     * Blocks a bee covers per tick on average.
     */
    private static final double FLIGHT_SPEED = 0.2;
    private static final int MIN_FLIGHT_TICKS = 8;
    private static final int MAX_FLIGHT_TICKS = 480;
    /**
     * A bee farther than the longest flight covers from where it is going, as after a teleport, is
     * put there at once instead of crossing the map.
     */
    private static final double MAX_FLIGHT_DISTANCE = FLIGHT_SPEED * MAX_FLIGHT_TICKS;
    private static final long MILLIS_PER_TICK = 50;

    private final long seed;
    private List<SwarmBeeData> bees = List.of();
    /**
     * key = slot id
     */
    private final Map<Integer, BeeFlight> flights = new HashMap<>();
    /**
     * Where the entities the bees' tracking waypoints move with are, see {@link BeeMotion#fly}.
     */
    private EntityTracker entityTracker = EntityTracker.NONE;

    protected AbstractBeeSwarm(long seed) {
        this.seed = seed;
    }

    /**
     * Sets what tells where the entities the bees strike are, as the combat that sends them there
     * knows. Each swarm has a single one.
     */
    public void setEntityTracker(EntityTracker entityTracker) {
        this.entityTracker = entityTracker;
    }

    public List<SwarmBeeData> getBees() {
        return bees;
    }

    /**
     * Replaces the roster. The flights of bees that left the swarm are dropped.
     *
     * @return whether the roster changed
     */
    protected boolean setBees(List<SwarmBeeData> current) {
        if (current.equals(bees)) return false;

        bees = List.copyOf(current);
        flights.keySet().retainAll(getSlotIds());
        return true;
    }

    /**
     * @return the slot ids of the bees in the roster
     */
    protected Set<Integer> getSlotIds() {
        return bees.stream()
                .map(SwarmBeeData::getSlotId)
                .collect(Collectors.toSet());
    }

    /**
     * A bee's seed depends on its slot only, so it keeps flying the same way when other slots change.
     *
     * @return the seed of the bee living in the slot
     */
    protected long getBeeSeed(int slotId) {
        return BeeRandom.hash(seed, slotId);
    }

    /**
     * @return the bee's place in {@link #getBees()}, or empty if no bee of the swarm lives in the slot
     */
    public OptionalInt indexOf(int slotId) {
        for (int index = 0; index < bees.size(); index++) {
            if (bees.get(index).getSlotId() == slotId) {
                return OptionalInt.of(index);
            }
        }
        return OptionalInt.empty();
    }

    public Optional<BeeFlight> getFlight(int slotId) {
        return Optional.ofNullable(flights.get(slotId));
    }

    public Collection<BeeFlight> getFlights() {
        return Collections.unmodifiableCollection(flights.values());
    }

    /**
     * Sends a bee on a flight, replacing whatever flight it had.
     */
    public void setFlight(BeeFlight flight) {
        flights.put(flight.getSlotId(), flight);
    }

    /**
     * @return whether the bee in the slot is on a flight that has not handed it back to the swarm yet
     */
    public boolean isFlying(int slotId, double tick) {
        BeeFlight flight = flights.get(slotId);
        return flight != null && !flight.isFinished(tick);
    }

    /**
     * @return whether the bee in the slot is flying back into the swarm: on a flight that ends at
     * {@link BeeWaypoint.Anchor#FOLLOW} and has not handed it back yet. Nothing holds such a bee, so
     * it is free to be sent somewhere else from where it is.
     */
    public boolean isReturning(int slotId, double tick) {
        BeeFlight flight = flights.get(slotId);
        if (flight == null || flight.isFinished(tick)) return false;

        List<BeeWaypoint> waypoints = flight.getWaypoints();
        return waypoints.get(waypoints.size() - 1).getAnchor() == BeeWaypoint.Anchor.FOLLOW;
    }

    /**
     * Forgets the flights that have handed their bees back to the swarm.
     */
    public void removeFinishedFlights(double tick) {
        flights.values().removeIf(flight -> flight.isFinished(tick));
    }

    public Optional<Location> getBeeLocation(int slotId, Location ownerLocation, double tick) {
        OptionalInt index = indexOf(slotId);
        return index.isPresent()
                ? Optional.of(locate(index.getAsInt(), ownerLocation, tick))
                : Optional.empty();
    }

    /**
     * @param index         the bee's place in {@link #getBees()}
     * @param ownerLocation where the owner stands, facing their yaw
     * @param tick          the server tick
     * @return where the bee is, on its flight if it has one
     */
    public Location locate(int index, Location ownerLocation, double tick) {
        SwarmBeeData bee = bees.get(index);
        BeeFlight flight = flights.get(bee.getSlotId());
        if (flight == null) {
            return locateFollowing(index, ownerLocation, tick);
        }

        double[] position = new double[3];
        BeeMotion.fly(flight, bee.getSeed(), index, tick,
                ownerLocation.getX(), ownerLocation.getY(), ownerLocation.getZ(), ownerLocation.getYaw(),
                entityTracker, position);
        return new Location(ownerLocation.getWorld(), position[0], position[1], position[2]);
    }

    /**
     * @return where the bee would be if it followed its owner, whether or not it is flying
     */
    public Location locateFollowing(int index, Location ownerLocation, double tick) {
        double[] offset = new double[3];
        BeeMotion.follow(bees.get(index).getSeed(), index, tick, offset);
        return offset(ownerLocation, offset);
    }

    /**
     * @return where the bee takes pollen from its owner's bag
     */
    public Location locateAtBag(int index, Location ownerLocation) {
        double[] offset = new double[3];
        BeeMotion.bag(bees.get(index).getSeed(), ownerLocation.getYaw(), offset);
        return offset(ownerLocation, offset);
    }

    private static Location offset(Location ownerLocation, double[] offset) {
        return new Location(
                ownerLocation.getWorld(),
                ownerLocation.getX() + offset[0],
                ownerLocation.getY() + offset[1],
                ownerLocation.getZ() + offset[2]
        );
    }

    /**
     * Plans the bee's flight from where it is now back into the swarm.
     *
     * @param anchor what the bee is at: the bag, which keeps moving with the owner until the bee
     *               leaves it, or a fixed point
     * @return the flight, or empty if the bee has left the swarm
     */
    public Optional<BeeFlight> flyBack(int slotId, BeeWaypoint.Anchor anchor, int tick, Location ownerLocation) {
        OptionalInt index = indexOf(slotId);
        if (index.isEmpty()) return Optional.empty();

        Location from = locate(index.getAsInt(), ownerLocation, tick);
        double distance = distance(from, locateFollowing(index.getAsInt(), ownerLocation, tick));
        if (distance > MAX_FLIGHT_DISTANCE) {
            return Optional.of(new BeeFlight(slotId, List.of(new BeeWaypoint(tick, BeeWaypoint.Anchor.FOLLOW, null))));
        }

        double[] point = anchor == BeeWaypoint.Anchor.BAG ? null : new double[]{from.getX(), from.getY(), from.getZ()};
        return Optional.of(new BeeFlight(slotId, List.of(
                new BeeWaypoint(tick, anchor, point),
                new BeeWaypoint(tick + flightTicks(distance), BeeWaypoint.Anchor.FOLLOW, null)
        )));
    }

    /**
     * @return how many ticks a bee takes to fly from one point to the other
     */
    public static int flightTicks(Location from, Location to) {
        return flightTicks(distance(from, to));
    }

    /**
     * @return the tick a bee leaving one point at the given tick reaches the other, which is that
     * same tick if the other point is farther than the longest flight covers
     */
    public static int arrivalTick(int tick, Location from, Location to) {
        double distance = distance(from, to);
        return distance > MAX_FLIGHT_DISTANCE ? tick : tick + flightTicks(distance);
    }

    /**
     * @return the duration of an animation in ticks, rounded up to a whole tick and at least one, so
     * a bee always stays long enough for the client to play it
     */
    public static int animationTicks(Duration duration) {
        long ticks = Math.ceilDiv(duration.toMillis(), MILLIS_PER_TICK);
        return Math.clamp(ticks, 1, Integer.MAX_VALUE / 2);
    }

    private static int flightTicks(double distance) {
        return Math.clamp((long) Math.ceil(distance / FLIGHT_SPEED), MIN_FLIGHT_TICKS, MAX_FLIGHT_TICKS);
    }

    private static double distance(Location from, Location to) {
        return from.toVector().distance(to.toVector());
    }

}
