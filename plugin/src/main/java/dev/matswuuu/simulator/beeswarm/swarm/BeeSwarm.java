package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;

import java.util.List;
import java.util.Map;
import java.util.Optional;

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

    public Optional<Location> getBeeLocation(int slotId, Location ownerLocation, double tick) {
        for (int index = 0; index < bees.size(); index++) {
            if (bees.get(index).getSlotId() == slotId) {
                return Optional.of(locate(index, ownerLocation, tick));
            }
        }
        return Optional.empty();
    }

    /**
     * @param index         the bee's place in {@link #getBees()}
     * @param ownerLocation where the owner stands
     * @param tick          the server tick
     * @return where the bee is
     */
    public Location locate(int index, Location ownerLocation, double tick) {
        double[] offset = new double[3];
        BeeMotion.follow(bees.get(index).getSeed(), index, tick, offset);
        return new Location(
                ownerLocation.getWorld(),
                ownerLocation.getX() + offset[0],
                ownerLocation.getY() + offset[1],
                ownerLocation.getZ() + offset[2]
        );
    }

}
