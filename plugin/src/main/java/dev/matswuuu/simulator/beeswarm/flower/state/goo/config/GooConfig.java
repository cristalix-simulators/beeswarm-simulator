package dev.matswuuu.simulator.beeswarm.flower.state.goo.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.List;

@Data
public class GooConfig {

    /** The blocks a gooed flower's under-block is randomly replaced with. */
    @NotEmpty
    private List<@Valid @NonNull GooBlockType> blockTypes;
    /** Share of the pollen collected from a gooed flower that is converted into honey, before the {@code goo-conversion} stat. */
    @DecimalMin("0")
    @DecimalMax("1")
    private double baseGooConversion;

}
