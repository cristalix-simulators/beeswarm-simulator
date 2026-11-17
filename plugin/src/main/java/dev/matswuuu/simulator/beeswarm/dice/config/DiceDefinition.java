package dev.matswuuu.simulator.beeswarm.dice.config;

import dev.matswuuu.simulator.beeswarm.dice.Dice;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.Map;

/**
 * A consumable that boosts {@code fieldAmount} random fields the player has access to with a timed
 * buff of stats, which only counts while they stand on one of those fields. Dice do not stack.
 * <pre>
 * - name: loaded-dice
 *   displayName: 'Нечестные кости'
 *   description: '...'
 *   textureDisplay:
 *     path: simulator:textures/item/dice/loaded-dice.png
 *   stats:
 *     pollen: 3
 *   duration: PT15M
 *   fieldAmount: 3
 * </pre>
 */
@Data
public class DiceDefinition implements GameObjectDefinition<Dice> {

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
     * How long the buff lasts after the last roll.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;
    /**
     * How many distinct fields a roll boosts, at most.
     */
    @Min(1)
    private int fieldAmount;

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
