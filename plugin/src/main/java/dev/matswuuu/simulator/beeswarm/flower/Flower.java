package dev.matswuuu.simulator.beeswarm.flower;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.Builder;
import lombok.Data;
import org.bukkit.Material;

import java.time.Duration;

@Builder
@Data
public class Flower {

    private final String name;
    private final BigNumber harvestValue;
    private final Material blockMaterial;
    private final byte blockData;
    private final Duration respawnTime;

}
