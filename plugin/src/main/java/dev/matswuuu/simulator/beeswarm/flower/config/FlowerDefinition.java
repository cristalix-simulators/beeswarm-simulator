package dev.matswuuu.simulator.beeswarm.flower.config;

import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.number.BigNumber;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.bukkit.Material;

import java.time.Duration;

@Data
public class FlowerDefinition {

    @NotBlank
    private String name;
    @NotNull
    private FlowerColor color;
    @NotNull
    private BigNumber harvestValue;
    @NotNull
    private Material blockMaterial;
    @Min(0)
    @Max(15)
    private byte blockData;
    @NotNull
    private Duration respawnTime;

}
