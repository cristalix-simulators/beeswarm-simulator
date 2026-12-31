package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class BeeEggConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull BeeEggDefinition> eggs;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return eggs;
    }

}
