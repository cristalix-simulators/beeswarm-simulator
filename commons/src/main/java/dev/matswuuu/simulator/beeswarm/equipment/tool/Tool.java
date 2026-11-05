package dev.matswuuu.simulator.beeswarm.equipment.tool;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;

@EqualsAndHashCode(callSuper = true)
@Data
public class Tool extends Equipment {

    public static final String TYPE = "tool";

    private Duration cooldown;
    private CollectPattern digPattern;

    @Override
    public EquipmentType getEquipmentType() {
        return EquipmentType.TOOL;
    }

}
