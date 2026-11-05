package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Material;
import org.bukkit.block.Block;

@Builder
@Data
public class Flower {

    private final String name;
    private final FlowerColor color;
    private final BigNumber harvestValue;
    private final Material blockMaterial;
    private final byte blockData;
    private final long respawnTimeMillis;
    private final Block block;

    private long nextRespawnTime;

    public boolean isAlive() {
        return System.currentTimeMillis() >= nextRespawnTime;
    }

    public boolean isReadyToRespawn() {
        return nextRespawnTime != 0 && System.currentTimeMillis() >= nextRespawnTime;
    }

}
