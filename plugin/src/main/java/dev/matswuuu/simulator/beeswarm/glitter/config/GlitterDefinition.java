package dev.matswuuu.simulator.beeswarm.glitter.config;

import dev.matswuuu.simulator.beeswarm.glitter.Glitter;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;

/**
 * A consumable that boosts the field its user stands on with a timed buff of stats, which only
 * counts while they stand on that field. The buff does not stack.
 * <pre>
 * - name: glitter
 *   displayName: 'Блестящий порошок'
 *   description: '...'
 *   textureDisplay:
 *     path: simulator:textures/item/glitter.png
 *   stats:
 *     pollen: 1
 *   duration: PT10M
 * </pre>
 */
@Data
public class GlitterDefinition implements GameObjectDefinition<Glitter> {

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
     * key = stat name, value = the bonus the buff gives, in the stat's own units.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull Double> stats;
    /**
     * How long the buff lasts after the last use.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;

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
