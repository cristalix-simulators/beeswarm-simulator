package dev.matswuuu.simulator.beeswarm.bee.ability.tornado;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.beeswarm.mob.config.BaseMobDefinition;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.model.EntityModelDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Set;

/**
 * A tornado spawns while its bee gathers. On collect, a tornado seen by the owner only appears where
 * the token lies and for {@code duration} travels at {@code speed} between random flowers of that
 * field. Every {@code collectInterval} it collects the {@code collectPattern} around itself, every
 * flower for its harvest value capped at {@code pollenAmount} plus {@code pollenPerLevelPercent}
 * percent of it per bee level, and every token of the owner within {@code tokenRadius} of it is
 * collected. Collecting the token off a field does nothing.
 * <pre>
 * - type: tornado
 *   tornadoModelDisplay:
 *     path: bedrock/beeswarm/tornado.model
 *     texturePath: texture
 *   entityTypeId: 30
 *   duration: PT10S
 *   speed: 6
 *   collectInterval: PT0.25S
 *   tokenRadius: 1.5
 *   collectPattern:
 *     type: static
 *     pattern:
 *       - '-+-'
 *       - '+++'
 *       - '-+-'
 *   pollenAmount: 10
 *   pollenPerLevelPercent: 5
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class TornadoAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The blocks collected, relative to the block the tornado stands in.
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
    /**
     * The model the tornado is drawn with.
     */
    @Valid
    @NotNull
    private EntityModelDisplay tornadoModelDisplay;
    /**
     * Network id of the vanilla living entity type the tornado is sent to its owner as, an armor
     * stand by default.
     */
    private int entityTypeId = 30;
    /**
     * How long the tornado lasts.
     */
    @NotNull
    @DurationMin(millis = 50)
    private Duration duration;
    /**
     * How fast the tornado travels, in blocks per second.
     */
    @DecimalMin(value = "0", inclusive = false)
    private double speed;
    /**
     * The time between two collects of the pattern, the first one right after the tornado appears.
     */
    @NotNull
    @DurationMin(millis = 50)
    private Duration collectInterval;
    /**
     * The largest horizontal distance, in blocks, from the tornado to a token it collects.
     */
    @DecimalMin("0")
    private double tokenRadius = 1.5;

    @AssertTrue(message = "entityTypeId must be the id of a living entity type")
    public boolean isLivingEntityType() {
        try {
            BaseMobDefinition.requireType(entityTypeId);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        TornadoAbility ability = copyTo(new TornadoAbility(), properties);
        ability.setCollectPattern(collectPattern);
        ability.setPollenAmount(pollenAmount);
        ability.setPollenPerLevelPercent(pollenPerLevelPercent);
        ability.setTornadoModelDisplay(tornadoModelDisplay);
        ability.setEntityTypeId(entityTypeId);
        ability.setDuration(duration);
        ability.setSpeed(speed);
        ability.setCollectInterval(collectInterval);
        ability.setTokenRadius(tokenRadius);
        return ability;
    }

}
