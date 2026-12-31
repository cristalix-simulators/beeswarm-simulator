package dev.matswuuu.simulator.beeswarm.flower.state.goo.config;

import dev.matswuuu.simulator.beeswarm.gumdrop.config.GumdropDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NonNull;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Data
public class GooConfig implements GameObjectConfig {

    /** The blocks a gooed flower's under-block is randomly replaced with. */
    @NotEmpty
    private List<@Valid @NonNull GooBlockType> blockTypes;
    /** Share of the pollen collected from a gooed flower that is converted into honey, before the {@code goo-conversion} stat. */
    @DecimalMin("0")
    @DecimalMax("1")
    private double baseGooConversion;
    /** The gumdrop items, which cover flowers with goo where they land. */
    @NotNull
    private Set<@Valid @NonNull GumdropDefinition> gumdrops = Set.of();

    @Override
    public Collection<? extends GameObjectDefinition<?>> getDefinitions() {
        return gumdrops;
    }

}
