package dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilitySpawnType;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbility;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityDefinition;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeAbilityProperties;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import gg.cristalix.wada.component.particle.data.texture.ParticleTexture;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * A gumdrop barrage spawns while its bee gathers. On collect, {@code count} free gumdrops fall on
 * random flowers of the field the owner stands on, as with a used gumdrop item, without taking one.
 * Collecting the token off a field does nothing. The gumdrop fields mean the same as in a gumdrop item.
 * <pre>
 * - type: gumdrop-barrage
 *   count: 8
 *   spreadRadius: 8
 *   blobRadius: 2.5
 *   gooDuration: PT20S
 *   fallHeight: 12
 *   fallTime: PT0.8S
 *   dropInterval: PT0.1S
 *   textures: [MEDIUM_SLIME_BLOB_0, MEDIUM_SLIME_BLOB_1, MEDIUM_SLIME_BLOB_2]
 *   size: 0.6
 *   splashParticle: SLIME
 * </pre>
 */
@Getter
@Setter
@ToString(callSuper = true)
public class GumdropBarrageAbilityDefinition extends BeeAbilityDefinition {

    private static final Set<AbilitySpawnType> SPAWN_TYPES = Set.of(AbilitySpawnType.GATHERING);

    /**
     * How many gumdrops fall.
     */
    @Min(1)
    private int count;
    /**
     * The largest horizontal distance, in blocks, from the owner to the flower a gumdrop lands on.
     */
    @DecimalMin("0")
    private double spreadRadius;
    /**
     * The largest distance, in blocks, from a landing flower to a flower its goo blob covers.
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
     * The height, in blocks, a gumdrop falls from.
     */
    @DecimalMin("0")
    private double fallHeight = 12;
    /**
     * How long a gumdrop falls, rounded up to a whole tick. Its goo spreads when it lands.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration fallTime;
    /**
     * The time between two gumdrops, rounded up to a whole tick; zero drops them all at once.
     */
    @NotNull
    private Duration dropInterval = Duration.ZERO;
    /**
     * The textures of a falling gumdrop, one picked at random per gumdrop.
     */
    @NotEmpty
    private List<@NotNull ParticleTexture> textures;
    /**
     * The size of a falling gumdrop.
     */
    @DecimalMin("0")
    private double size = 0.5;
    /**
     * The particle played where a gumdrop lands.
     */
    @NotNull
    private WadaParticle splashParticle = WadaParticle.SLIME;

    @Override
    public Set<AbilitySpawnType> getSpawnTypes() {
        return SPAWN_TYPES;
    }

    @Override
    public BeeAbility build(BeeAbilityProperties properties) {
        GumdropBarrageAbility ability = copyTo(new GumdropBarrageAbility(), properties);
        ability.setCount(count);
        ability.setSpreadRadius(spreadRadius);
        ability.setBlobRadius(blobRadius);
        ability.setGooDuration(gooDuration);
        ability.setFallHeight(fallHeight);
        ability.setFallTime(fallTime);
        ability.setDropInterval(dropInterval);
        ability.setTextures(textures.stream()
                .map(Enum::name)
                .toList());
        ability.setSize(size);
        ability.setSplashParticle(splashParticle.name());
        return ability;
    }

}
