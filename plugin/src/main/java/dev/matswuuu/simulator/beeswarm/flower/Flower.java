package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.simulator.beeswarm.flower.state.FlowerState;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Flowers are equal when they grow in the same block of the same world.
 */
@Builder
@Getter
@Setter
public class Flower {

    private final String name;
    /**
     * The name of the field the flower grows on.
     */
    private final String fieldName;
    private final FlowerColor color;
    private final BigNumber harvestValue;
    private final Material blockMaterial;
    private final byte blockData;
    private final long respawnTimeMillis;
    private final Block block;
    /**
     * The block under the flower as the field was built, which states that replace it restore.
     */
    private final Material underBlockMaterial;
    private final byte underBlockData;

    private long nextRespawnTime;
    /**
     * key = state class. Changed by {@link FlowerService} only.
     */
    @Builder.Default
    private final Map<Class<? extends FlowerState>, FlowerState> states = new HashMap<>();

    public boolean isAlive() {
        return System.currentTimeMillis() >= nextRespawnTime;
    }

    public boolean isReadyToRespawn() {
        return nextRespawnTime != 0 && System.currentTimeMillis() >= nextRespawnTime;
    }

    public <T extends FlowerState> Optional<T> getState(Class<T> type) {
        return Optional.ofNullable(type.cast(states.get(type)));
    }

    public boolean hasState(Class<? extends FlowerState> type) {
        return states.containsKey(type);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flower other)) return false;
        return block.getBlockKey() == other.block.getBlockKey()
                && block.getWorld().getUID().equals(other.block.getWorld().getUID());
    }

    @Override
    public int hashCode() {
        return 31 * block.getWorld().getUID().hashCode() + Long.hashCode(block.getBlockKey());
    }

}
