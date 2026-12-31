package dev.matswuuu.simulator.beeswarm.bee.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@Data
public class BeeAbilityProperties {

    /**
     * The name of the {@link dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition} the bee can spawn.
     */
    @NotBlank
    private String name;
    /**
     * The chance of spawning the ability, from 0 to 1.
     */
    @DecimalMin("0")
    @DecimalMax("1")
    private double probability;
    /**
     * The least time between two spawns of the ability by the same bee.
     */
    @NotNull
    @DurationMin(millis = 0)
    private Duration spawnCooldown;

}
