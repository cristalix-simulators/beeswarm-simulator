package dev.matswuuu.simulator.beeswarm.bee.ability;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Set;

/**
 * An ability a bee spawns as a token next to its owner, which the owner collects by walking into it.
 *
 * <p>Concrete abilities are registered as a {@code NamedType} in {@code BeeSwarmPlugin} and need a
 * {@link BeeAbilityHandler} registered in {@link BeeAbilityService}, which applies the ability on
 * collect.
 *
 * <p>Abilities are equal by {@link #getName() name}, so subclasses must not override
 * {@code equals}/{@code hashCode}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class BeeAbility {

    /**
     * The name {@link dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties} refer to the
     * ability by.
     */
    @NotBlank
    @EqualsAndHashCode.Include
    private String name;
    @NotBlank
    private String displayName;
    /**
     * The model the ability's token is drawn with.
     */
    @NotNull
    private ModelDisplay modelDisplay;
    /**
     * How long a token stays before it despawns uncollected.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration tokenLifetime;

    /**
     * The bee activities during which this ability may spawn.
     */
    @JsonIgnore
    public abstract Set<AbilitySpawnType> getSpawnTypes();

}
