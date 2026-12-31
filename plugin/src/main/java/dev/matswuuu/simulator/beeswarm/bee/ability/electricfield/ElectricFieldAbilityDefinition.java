package dev.matswuuu.simulator.beeswarm.bee.ability.electricfield;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

/**
 * An electric field spawns while its bee gathers or idles. On collect, the owner is surrounded by a
 * field for {@code duration}: every other ability token of theirs within {@code radius} is collected
 * on its own, except other electric fields, and they have a buff of {@code stats}. Collecting it
 * again while the field lasts restarts the duration and adds a buff stack, up to {@code maxStacks}.
 * <pre>
 * - type: electric-field
 *   radius: 6
 *   duration: PT10S
 *   buffTextureDisplay:
 *     path: ...
 *   stats:
 *     critical-chance: 0.05
 *   maxStacks: 1
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class ElectricFieldAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING, AbilitySpawnType.IDLING);

    /**
     * How far from the owner, in blocks, the field collects tokens.
     */
    @DecimalMin(value = "0", inclusive = false)
    private double radius;
    /**
     * How long the field and its buff last after the last collect.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;
    /**
     * The icon the buff HUD shows for the buff of the field.
     */
    @Valid
    @NotNull
    private TextureDisplay buffTextureDisplay;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units. Empty for a field
     * without a buff.
     */
    @NotNull
    private Map<@NotBlank String, @NotNull Double> stats = Map.of();
    /**
     * The most stacks the buff reaches; further collects only restart the duration.
     */
    @Min(1)
    private int maxStacks = 1;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        ElectricFieldAbility ability = copyTo(new ElectricFieldAbility(), properties);
        ability.setRadius(radius);
        ability.setDuration(duration);
        ability.setBuffTextureDisplay(buffTextureDisplay);
        ability.setStats(Map.copyOf(stats));
        ability.setMaxStacks(maxStacks);
        return ability;
    }

}
