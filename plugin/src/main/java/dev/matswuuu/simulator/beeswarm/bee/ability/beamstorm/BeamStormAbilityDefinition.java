package dev.matswuuu.simulator.beeswarm.bee.ability.beamstorm;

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
 * A beam storm spawns while its bee gathers. On collect, {@code beamCount} beams strike random alive
 * flowers of the field the token was collected on, one every {@code beamInterval}, and each beam collects
 * the {@code collectPattern} around the flower it hits.
 * <pre>
 * - type: beam-storm
 *   beamCount: 12
 *   beamInterval: PT0.25S
 *   collectPattern:
 *     type: static
 *     pattern:
 *       - '-+-'
 *       - '+++'
 *       - '-+-'
 *   flowerColors:
 *     WHITE: 1.0
 *     RED: 1.0
 *     BLUE: 1.0
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class BeamStormAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * How many beams strike in total.
     */
    @Min(1)
    private int beamCount;
    /**
     * The time between two beams, rounded up to a whole tick.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration beamInterval;
    /**
     * The blocks one beam collects, relative to the flower it hits.
     */
    @NotNull
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are neither hit nor collected.
     */
    @NotEmpty
    private Map<@NotNull FlowerColor, @NotNull @DecimalMin("0") Double> flowerColors;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        BeamStormAbility ability = copyTo(new BeamStormAbility(), properties);
        ability.setBeamCount(beamCount);
        ability.setBeamInterval(beamInterval);
        ability.setCollectPattern(collectPattern);
        ability.setFlowerColors(Map.copyOf(flowerColors));
        return ability;
    }

}
