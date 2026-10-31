package dev.matswuuu.simulator.beeswarm.hive.config;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

}
