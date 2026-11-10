package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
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
 * A mark spawns while its bee gathers. On collect, it is placed on a random flower of the field the
 * token lies on and lasts {@code duration} plus {@code perLevelDuration} per level of the bee. While
 * the owner stands in it, they get {@code stats}; every overlapping mark of the same ability they
 * stand in adds a stack, up to {@code maxStacks}.
 * <pre>
 * - type: mark
 *   markModelDisplay:
 *     path: bedrock/beeswarm/mark.model
 *     texturePath: pollen-mark
 *   buffTextureDisplay:
 *     path: ...
 *   size: 7
 *   duration: PT7S
 *   perLevelDuration: PT0.2S
 *   stats:
 *     pollen: 0.5
 *   maxStacks: 1
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class MarkAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The model the mark is drawn with on the ground.
     */
    @NotNull
    private ModelDisplay markModelDisplay;
    /**
     * The icon the buff HUD shows for the buff of the mark.
     */
    @Valid
    @NotNull
    private TextureDisplay buffTextureDisplay;
    /**
     * The width of the square the mark covers on x and z, in blocks, centered on its flower.
     */
    @DecimalMin(value = "0", inclusive = false)
    private double size;
    /**
     * How long the mark lasts at bee level 0.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;
    /**
     * How much longer the mark lasts per level of the bee that spawned it.
     */
    @NotNull
    @DurationMin(millis = 0)
    private Duration perLevelDuration = Duration.ZERO;
    /**
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull Double> stats;
    /**
     * The most stacks standing in overlapping marks gives.
     */
    @Min(1)
    private int maxStacks = 1;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        MarkAbility ability = copyTo(new MarkAbility(), properties);
        ability.setMarkModelDisplay(markModelDisplay);
        ability.setBuffTextureDisplay(buffTextureDisplay);
        ability.setSize(size);
        ability.setDuration(duration);
        ability.setPerLevelDuration(perLevelDuration);
        ability.setStats(Map.copyOf(stats));
        ability.setMaxStacks(maxStacks);
        return ability;
    }

}
