package dev.matswuuu.simulator.beeswarm.sprout.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class SproutConfig {

    @NotEmpty
    private Set<@Valid @NonNull SproutDefinition> sprouts;

}
