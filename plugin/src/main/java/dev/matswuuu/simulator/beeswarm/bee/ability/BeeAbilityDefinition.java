package dev.matswuuu.simulator.beeswarm.bee.ability;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.EnumSet;
import java.util.Set;

/**
 * An ability a bee spawns as a token next to its owner, which the owner collects by walking into it.
 *
 * <p>Concrete definitions are registered as a {@code NamedType} in {@code BeeSwarmPlugin}, and
 * {@link #build(BeeAbilityProperties) build} their own {@link BeeAbility} subclass, which needs a
 * {@link BeeAbilityHandler} registered in {@link BeeAbilityService} that applies the ability on
 * collect.
 *
 * <p>Definitions are equal by {@link #getName() name}, so subclasses must not override
 * {@code equals}/{@code hashCode}.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class BeeAbilityDefinition {

    /**
     * The name {@link BeeAbilityProperties} refer to the ability by.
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

    /**
     * Builds the ability a bee has from this definition and the bee's properties of it.
     *
     * <p>Implementations create their {@link BeeAbility} subclass and pass it to
     * {@link #copyTo(BeeAbility, BeeAbilityProperties)}.
     */
    public abstract BeeAbility build(BeeAbilityProperties properties);

    /**
     * Copies the properties of this definition and the given bee properties to the ability.
     *
     * @return the given ability
     */
    protected <T extends BeeAbility> T copyTo(T ability, BeeAbilityProperties properties) {
        ability.setName(name);
        ability.setDisplayName(displayName);
        ability.setModelDisplay(modelDisplay);
        ability.setTokenLifetime(tokenLifetime);
        ability.setSpawnTypes(getSpawnTypes());
        ability.setProbability(properties.getProbability());
        ability.setSpawnCooldown(properties.getSpawnCooldown());
        return ability;
    }

}
