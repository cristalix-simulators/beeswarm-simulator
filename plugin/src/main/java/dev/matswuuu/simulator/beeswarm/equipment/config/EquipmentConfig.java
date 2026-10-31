package dev.matswuuu.simulator.beeswarm.equipment.config;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
public class EquipmentConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull EquipmentDefinition> equipment;
    /**
     * Names of the equipment given to a player for every slot that is still empty.
     */
    @NotNull
    private Set<@NotBlank String> initialEquipment = Collections.emptySet();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return equipment;
    }

    public Optional<EquipmentDefinition> getDefinition(String name) {
        return equipment.stream()
                .filter(definition -> definition.getName().equals(name))
                .findFirst();
    }

    @AssertTrue(message = "Initial equipment must reference known equipment, at most one per equipment type")
    public boolean isInitialEquipmentValid() {
        Map<String, EquipmentDefinition> definitions = equipment.stream()
                .collect(Collectors.toMap(EquipmentDefinition::getName, Function.identity(), (a, _) -> a));
        return initialEquipment.stream().allMatch(definitions::containsKey);
    }

}
