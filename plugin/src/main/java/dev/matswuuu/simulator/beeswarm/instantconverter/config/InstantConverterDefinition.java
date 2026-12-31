package dev.matswuuu.simulator.beeswarm.instantconverter.config;

import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverter;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

/**
 * A consumable that converts all the pollen in its user's bag into honey at once.
 * Listed under {@code instantConverters} in the instant converter config.
 * <pre>
 * instantConverters:
 * - name: instant-converter
 *   displayName: 'Мгновенный конвертер'
 *   description: '...'
 *   bonusHoneyPercent: 0.05
 *   textureDisplay:
 *     path: ...
 * </pre>
 */
@Data
public class InstantConverterDefinition implements GameObjectDefinition<InstantConverter> {

    @NotBlank
    private String name;
    @NotBlank
    private String displayName;
    @NotBlank
    private String description;
    /**
     * Extra honey on top of a regular conversion, as a fraction from 0 to 1: {@code 0.1} is +10%.
     */
    @DecimalMin("0")
    @DecimalMax("1")
    private double bonusHoneyPercent;
    @Valid
    @NotNull
    private TextureDisplay textureDisplay;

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
