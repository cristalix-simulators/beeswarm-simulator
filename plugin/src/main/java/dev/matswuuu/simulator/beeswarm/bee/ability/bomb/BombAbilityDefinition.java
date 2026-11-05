package dev.matswuuu.simulator.beeswarm.bee.ability.bomb;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.flower.FlowerColor;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Map;
import java.util.Set;

/**
 * A bomb spawns while its bee gathers and collects the flowers around the owner on collect.
 * <pre>
 * - type: bomb
 *   collectPattern:
 *     type: static
 *     pattern:
 *       - '-+-'
 *       - '+++'
 *       - '-+-'
 *   flowerColors:
 *     RED: 1.0
 *     WHITE: 0.5
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class BombAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The blocks collected, relative to the block the owner stands in.
     */
    @NotNull
    private CollectPattern collectPattern;
    /**
     * key = flower color, value = the share of a flower's pollen collected from flowers of this
     * color, {@code 1} for all of it. Flowers of a color missing here are not collected.
     */
    @NotEmpty
    private Map<@NotNull FlowerColor, @NotNull @DecimalMin("0") Double> flowerColors;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        BombAbility ability = copyTo(new BombAbility(), properties);
        ability.setCollectPattern(collectPattern);
        ability.setFlowerColors(Map.copyOf(flowerColors));
        return ability;
    }

}
