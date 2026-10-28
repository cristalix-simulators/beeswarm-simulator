package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BeeDefinition implements GameObjectDefinition<Bee> {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return "";
    }

}
