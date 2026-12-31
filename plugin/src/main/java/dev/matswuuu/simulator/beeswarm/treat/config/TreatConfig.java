package dev.matswuuu.simulator.beeswarm.treat.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class TreatConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull TreatDefinition> treats;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return treats;
    }

}
