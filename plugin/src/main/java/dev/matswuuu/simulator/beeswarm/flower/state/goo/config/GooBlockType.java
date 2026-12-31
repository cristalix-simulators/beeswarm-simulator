package dev.matswuuu.simulator.beeswarm.flower.state.goo.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.bukkit.Material;

@Data
public class GooBlockType {

    @NotNull
    private Material material;
    @Min(0)
    @Max(15)
    private byte data;

}
