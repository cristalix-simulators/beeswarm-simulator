package dev.matswuuu.simulator.beeswarm.bee.ability.buff;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;
import java.util.Set;

/**
 * A buff spawns while its bee gathers or idles and gives the owner a timed bonus to stats on
 * collect. Every collect while the buff lasts adds a stack, up to {@code maxStacks}, and restarts
 * the duration.
 * <pre>
 * - type: buff
 *   buffTextureDisplay:
 *     path: ...
 *   stats:
 *     pollen: 0.1
 *     critical-chance: 0.02
 *   duration: PT15S
 *   maxStacks: 5
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class BuffAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING, AbilitySpawnType.IDLING);

    /**
     * The icon the buff HUD shows for the buff.
     */
    @Valid
    @NotNull
    private TextureDisplay buffTextureDisplay;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull Double> stats;
    /**
     * How long the buff lasts after its last collect.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;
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
        BuffAbility ability = copyTo(new BuffAbility(), properties);
        ability.setBuffTextureDisplay(buffTextureDisplay);
        ability.setStats(Map.copyOf(stats));
        ability.setDuration(duration);
        ability.setMaxStacks(maxStacks);
        return ability;
    }

}
