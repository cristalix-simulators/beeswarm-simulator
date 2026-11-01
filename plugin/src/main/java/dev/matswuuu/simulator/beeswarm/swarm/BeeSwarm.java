package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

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
 * One player's swarm: which bees follow them, in which order, and how each of them flies.
 */
public class BeeSwarm {

    @Getter
    private final BeeSwarmPlayer owner;
    private final long seed;
    @Getter
    private List<SwarmBeeData> bees = List.of();
    /**
     * key = slot id
     */
    private final Map<Integer, BeeFlight> flights = new HashMap<>();
    /**
     * Whether the owner sees where the server puts each bee.
     */
    @Getter
    @Setter
    private boolean debug;

    public BeeSwarm(BeeSwarmPlayer owner, long seed) {
        this.owner = owner;
        this.seed = seed;
    }

    /**
     * Rebuilds the roster from the owner's hive slots: every slot holding a bee, ordered by slot id.
     * A bee's seed depends on its slot only, so it keeps flying the same way when other slots change.
     * The flights of bees that left the swarm are dropped.
     *
     * @return whether the roster changed
     */
    public boolean refresh() {
        List<SwarmBeeData> current = owner.getHiveSlots().entrySet().stream()
                .filter(entry -> entry.getValue().getBee() != null)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> toData(entry.getKey(), entry.getValue().getBee()))
                .toList();
        if (current.equals(bees)) return false;

        bees = current;
        Set<Integer> slotIds = current.stream()
                .map(SwarmBeeData::getSlotId)
                .collect(Collectors.toSet());
        flights.keySet().retainAll(slotIds);
        return true;
    }

    private SwarmBeeData toData(int slotId, Bee bee) {
        ModelDisplay model = bee.getModelDisplay();
        return new SwarmBeeData(
                slotId,
                BeeRandom.hash(seed, slotId),
                model != null && model.isValid() ? model : null
        );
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
                ownerLocation.getX(), ownerLocation.getY(), ownerLocation.getZ(), ownerLocation.getYaw(), position);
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

}
