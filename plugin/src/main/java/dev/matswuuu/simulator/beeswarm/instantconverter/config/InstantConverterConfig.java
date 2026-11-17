package dev.matswuuu.simulator.beeswarm.instantconverter.config;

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
public class InstantConverterConfig implements GameObjectConfig {

    @NotEmpty
    private Set<@Valid @NonNull InstantConverterDefinition> instantConverters;
    @Valid
    @NotNull
    private InstantConverterZoneProperties zone = new InstantConverterZoneProperties();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return instantConverters;
    }

}
