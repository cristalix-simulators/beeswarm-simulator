package dev.matswuuu.simulator.beeswarm.hive.config;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class HiveSlotDefinition {

    public static final String SPAWN_POINT = "hive-slot";

    @NotBlank
    private String id;
    /**
     * Supports the {@code %index%} (1-based) placeholder.
     */
    @NotBlank
    private String displayName;
    @NotNull
    private ModelDisplay modelDisplay;
    /**
     * Where a bee converting pollen spins in the slot: x, y and z in blocks from the slot's point
     * on the map.
     */
    @NotNull
    @Size(min = 3, max = 3)
    private double[] beeOffset = {0, 0.5, 0};

}
