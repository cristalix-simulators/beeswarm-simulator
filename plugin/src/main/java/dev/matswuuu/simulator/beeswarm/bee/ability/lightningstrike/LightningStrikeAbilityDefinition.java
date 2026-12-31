package dev.matswuuu.simulator.beeswarm.bee.ability.lightningstrike;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.number.BigNumber;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

/**
 * A lightning strike spawns while its bee gathers. On collect, lightning strikes the token and
 * collects the {@code collectPattern} around it, every flower for its harvest value capped at
 * {@code pollenAmount} plus {@code pollenPerLevelPercent} percent of it per bee level.
 * <pre>
 * - type: lightning-strike
 *   collectPattern:
 *     type: static
 *     pattern:
 *       - '-+-'
 *       - '+++'
 *       - '-+-'
 *   pollenAmount: 50
 *   pollenPerLevelPercent: 5
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class LightningStrikeAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The blocks collected, relative to the block the token lies in.
     */
    @NotNull
    private CollectPattern collectPattern;
    /**
     * The most pollen taken from one flower's harvest value at bee level 0, as a tool caps it.
     */
    @NotNull
    private BigNumber pollenAmount;
    /**
     * How many percent of {@code pollenAmount} are added per bee level, {@code 5} for +5% a level.
     */
    @DecimalMin("0")
    private double pollenPerLevelPercent;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        LightningStrikeAbility ability = copyTo(new LightningStrikeAbility(), properties);
        ability.setCollectPattern(collectPattern);
        ability.setPollenAmount(pollenAmount);
        ability.setPollenPerLevelPercent(pollenPerLevelPercent);
        return ability;
    }

}
