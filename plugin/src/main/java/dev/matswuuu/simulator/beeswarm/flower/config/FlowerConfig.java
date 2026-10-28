package dev.matswuuu.simulator.beeswarm.flower.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.NonNull;

import java.util.Set;

@Data
public class FlowerConfig {

    @NotEmpty
    private Set<@Valid @NonNull FlowerDefinition> flowers;

}
