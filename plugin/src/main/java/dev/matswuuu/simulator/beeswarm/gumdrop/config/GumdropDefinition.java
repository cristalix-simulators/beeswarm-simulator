package dev.matswuuu.simulator.beeswarm.gumdrop.config;

import dev.matswuuu.simulator.beeswarm.gumdrop.Gumdrop;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import gg.cristalix.wada.component.particle.data.texture.ParticleTexture;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.List;

/**
 * A consumable that drops {@code count} gumdrops on random flowers of the field its user stands on.
 * Each gumdrop falls from {@code fallHeight} blocks for {@code fallTime}, and where it lands it covers
 * a blob of flowers up to {@code blobRadius} blocks wide with goo for {@code gooDuration}.
 * Listed under {@code gumdrops} in the goo config.
 * <pre>
 * gumdrops:
 * - name: gumdrops
 *   displayName: 'Мармеладки'
 *   description: '...'
 *   textureDisplay:
 *     path: ...
 *   count: 5
 *   spreadRadius: 6
 *   blobRadius: 2.5
 *   gooDuration: PT30S
 *   fallHeight: 12
 *   fallTime: PT0.8S
 *   dropInterval: PT0.15S
 *   textures: [MEDIUM_SLIME_BLOB_0, MEDIUM_SLIME_BLOB_1, MEDIUM_SLIME_BLOB_2]
 *   size: 0.6
 *   splashParticle: SLIME
 * </pre>
 */
@Data
public class GumdropDefinition implements GameObjectDefinition<Gumdrop> {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String description;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;
    /**
     * How many gumdrops one use drops.
     */
    @Min(1)
    private int count;
    /**
     * The largest horizontal distance, in blocks, from the user to the flower a gumdrop lands on.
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
     * The time between two gumdrops of one use, rounded up to a whole tick; zero drops them all at once.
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
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public Display getDisplay() {
        return textureDisplay;
    }

}
