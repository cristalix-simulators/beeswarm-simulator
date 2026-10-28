package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class BeeConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull BeeDefinition> bees;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return bees;
    }

}
