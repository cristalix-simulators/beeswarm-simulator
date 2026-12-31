package dev.matswuuu.simulator.beeswarm.buffitem.config;

import dev.matswuuu.simulator.beeswarm.buffitem.BuffItem;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A consumable that gives its user a timed buff of stats. Every use while the buff lasts adds a
 * stack, up to {@code maxStacks}, and restarts the duration.
 * <pre>
 * - name: blue-extract
 *   displayName: 'Синий экстракт'
 *   description: '...'
 *   textureDisplay:
 *     path: ...
 *   stats:
 *     blue-pollen: 0.5
 *   duration: PT10M
 *   maxStacks: 1
 * </pre>
 */
@Data
public class BuffItemDefinition implements GameObjectDefinition<BuffItem> {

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
     * key = stat name, value = the bonus one stack gives, in the stat's own units.
     */
    @NotEmpty
    private Map<@NotBlank String, @NotNull Double> stats;
    /**
     * How long the buff lasts after the last use.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration duration;
    /**
     * The most stacks the buff reaches; further uses only restart the duration.
     */
    @Min(1)
    private int maxStacks = 1;
    /**
     * Names of the buff items that cannot be used while this item's buff is active. The exclusion
     * has to be written on both items to hold in both directions.
     */
    private List<@NotBlank String> unusable = new ArrayList<>();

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
