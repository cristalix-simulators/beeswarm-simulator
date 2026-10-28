package dev.matswuuu.simulator.beeswarm.equipment.tool.config;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.game.GameObject;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;

@EqualsAndHashCode(callSuper = true)
@Data
public class ToolDefinition extends EquipmentDefinition {

    /**
     * Delay between two collect swings.
     */
    @NotNull
    @DurationMin(millis = 1)
    private Duration cooldown;
    /**
     * Collect radius in blocks around the targeted flower.
     */
    @Min(0)
    private int radius;

    @Override
    public EquipmentType getEquipmentType() {
        return EquipmentType.TOOL;
    }

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof Tool)) {
            return false;
        }
        return super.supports(object);
    }

}
