package dev.matswuuu.simulator.beeswarm.equipment.config;

import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.Set;

@Data
public class EquipmentConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull EquipmentDefinition> equipment;

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return equipment;
    }

}
