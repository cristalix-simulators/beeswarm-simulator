package dev.matswuuu.simulator.beeswarm.bee.config;

import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class BeeConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull BeeDefinition> bees;
    /**
     * The abilities bees can spawn, referred to by name from {@link BeeDefinition#getAbilities()}.
     */
    @NotNull
    private Set<@Valid @NotNull BeeAbilityDefinition> abilities = Set.of();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return bees;
    }

}
