package dev.matswuuu.simulator.beeswarm.hive.config;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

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
     * Texture of the slot model while the occupant has no texture in {@link #beeTextures}, or the
     * slot is empty.
     */
    @NotBlank
    private String emptyTexture;
    /**
     * key = bee name, value = texture of the slot model while that bee occupies it
     */
    @NotEmpty
    private Map<@NotBlank String, @NotBlank String> beeTextures;
    /**
     * Where a bee converting pollen stays in the slot: x, y and z in blocks from the slot's point
     * on the map.
     */
    @NotNull
    @Size(min = 3, max = 3)
    private double[] beeOffset = {0, 0, 0};

}
