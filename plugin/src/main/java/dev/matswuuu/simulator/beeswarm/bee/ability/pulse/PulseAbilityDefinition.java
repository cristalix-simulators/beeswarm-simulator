package dev.matswuuu.simulator.beeswarm.bee.ability.pulse;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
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
 * A pulse spawns while its bee gathers. On collect, it hops from the token to random bees of its
 * color in the owner's swarm, each within {@code hopRange} of where the pulse is and each at most
 * once, up to {@code maxHops} bees. Every bee it hits collects the {@code collectPattern} around
 * itself, each flower at the share of its color times {@code 1 + perLevelBonus × level} of the bee
 * that spawned the token.
 * <pre>
 * - type: red-pulse
 *   maxHops: 12
 *   hopRange: 12
 *   hopInterval: PT0.2S
 *   perLevelBonus: 0.05
 *   collectPattern:
 *     type: static
 *     pattern:
 *       - '-+-'
 *       - '+++'
 *       - '-+-'
 *   flowerColors:
 *     RED: 1.0
 *     WHITE: 0.5
 *     BLUE: 0.25
 * </pre>
 *
 * <p>Each kind of pulse has its own subclass, which only builds its own {@link PulseAbility}.
 */
@Getter
@Setter
@ToString(callSuper = true)
public abstract class PulseAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The most bees the pulse hits.
     */
    @Min(1)
    private int maxHops;
    /**
     * How far, in blocks, the pulse can hop from where it is to the next bee.
     */
    @DecimalMin(value = "0", inclusive = false)
    private double hopRange;
    /**
     * How long one hop takes, rounded up to a whole tick.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration hopInterval;
    /**
     * The blocks collected at every bee hit, relative to the block the bee is in.
     */
    @NotNull
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are not collected.
     */
    @NotEmpty
    private Map<@NotNull FlowerColor, @NotNull @DecimalMin("0") Double> flowerColors;
    /**
     * The share the collected pollen grows by per level of the bee that spawned the token.
     */
    @DecimalMin("0")
    private double perLevelBonus;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        PulseAbility ability = copyTo(createAbility(), properties);
        ability.setMaxHops(maxHops);
        ability.setHopRange(hopRange);
        ability.setHopInterval(hopInterval);
        ability.setCollectPattern(collectPattern);
        ability.setFlowerColors(Map.copyOf(flowerColors));
        ability.setPerLevelBonus(perLevelBonus);
        return ability;
    }

    /**
     * @return a new, empty pulse of this definition's kind
     */
    protected abstract PulseAbility createAbility();

}
