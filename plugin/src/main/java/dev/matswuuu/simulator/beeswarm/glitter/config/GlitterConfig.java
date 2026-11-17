package dev.matswuuu.simulator.beeswarm.glitter.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class GlitterConfig implements GameObjectConfig {

    @NotNull
    private Set<@Valid @NonNull GlitterDefinition> glitters;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return glitters;
    }

}
