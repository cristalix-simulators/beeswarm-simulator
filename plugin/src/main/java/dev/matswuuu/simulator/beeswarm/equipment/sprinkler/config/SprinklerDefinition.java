package dev.matswuuu.simulator.beeswarm.equipment.sprinkler.config;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.Sprinkler;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

/**
 * A sprinkler the player places on a field. Every {@code usageInterval}, each placed sprinkler
 * restores the collected flowers within {@code radius} blocks of it; the player can have up to
 * {@code count} placed at once.
 * <pre>
 * - type: sprinkler
 *   name: sprinkler-1
 *   ...
 *   modelDisplay:
 *     path: bedrock/beeswarm/sprinkler.model
 *     texturePath: sprinkler
 *   radius: 3
 *   usageInterval: PT2S
 *   count: 1
 * </pre>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SprinklerDefinition extends EquipmentDefinition {

    /**
     * The model a placed sprinkler is drawn with.
     */
    @NotNull
    private ModelDisplay modelDisplay;
    /**
     * How far from a placed sprinkler flowers are restored, in blocks, on x and z.
     */
    @Min(1)
    private int radius;
    /**
     * The time between two uses of a placed sprinkler.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration usageInterval;
    /**
     * The most sprinklers the player can have placed at once.
     */
    @Min(1)
    private int count = 1;

    @Override
    public EquipmentType getEquipmentType() {
        return EquipmentType.SPRINKLER;
    }

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof Sprinkler)) {
            return false;
        }
        return super.supports(object);
    }

}
