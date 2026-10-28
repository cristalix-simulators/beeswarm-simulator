package dev.matswuuu.simulator.beeswarm.equipment.tool.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.persistent.EquipmentDocument;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ToolDocument extends EquipmentDocument<Tool> {

    @Override
    protected Tool read() {
        return new Tool();
    }

}
