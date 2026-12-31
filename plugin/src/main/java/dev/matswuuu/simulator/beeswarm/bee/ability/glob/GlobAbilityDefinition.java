package dev.matswuuu.simulator.beeswarm.bee.ability.glob;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Set;

/**
 * A glob spawns while its bee gathers. On collect, the flowers of the field the token lies on, in a
 * random blob up to {@code blobRadius} blocks around the flower nearest to the token, are covered with
 * goo for {@code gooDuration}. Collecting the token off a field does nothing.
 * <pre>
 * - type: glob
 *   blobRadius: 4
 *   gooDuration: PT30S
 *   splashParticle: SLIME
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class GlobAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * The largest distance, in blocks, from the blob's center flower to a flower it covers.
     */
    @DecimalMin("0")
    private double blobRadius;
    /**
     * How long the goo stays on a covered flower.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration gooDuration;
    /**
     * The particle played at the blob's center.
     */
    @NotNull
    private WadaParticle splashParticle = WadaParticle.SLIME;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        GlobAbility ability = copyTo(new GlobAbility(), properties);
        ability.setBlobRadius(blobRadius);
        ability.setGooDuration(gooDuration);
        ability.setSplashParticle(splashParticle.name());
        return ability;
    }

}
