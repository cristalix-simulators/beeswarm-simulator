package dev.matswuuu.simulator.beeswarm.bee.ability.config;

import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BeeAbilityDefinition {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    private ModelDisplay modelDisplay;

}
