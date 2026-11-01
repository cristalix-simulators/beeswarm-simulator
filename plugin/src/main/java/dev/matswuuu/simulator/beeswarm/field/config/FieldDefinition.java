package dev.matswuuu.simulator.beeswarm.field.config;

import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Range;

import java.util.Map;

@Data
public class FieldDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;
    @NotBlank
    private String zone;
    /**
     * key = flower name
     * value = this flower percentage on field
     */
    @NotEmpty
    private Map<@NotBlank String, @Range(min = 0, max = 1) Double> flowers;

}
