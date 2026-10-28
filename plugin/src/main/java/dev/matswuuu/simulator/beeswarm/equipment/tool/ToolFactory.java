package dev.matswuuu.simulator.beeswarm.equipment.tool;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentFactory;
import dev.matswuuu.simulator.beeswarm.equipment.tool.config.ToolDefinition;
import dev.matswuuu.simulator.stat.StatService;

public class ToolFactory extends EquipmentFactory<ToolDefinition, Tool> {

    public ToolFactory(StatService statService) {
        super(statService);
    }

    @Override
    public Class<?> getDefinitionType() {
        return ToolDefinition.class;
    }

    @Override
    protected Tool newEquipment() {
        return new Tool();
    }

    @Override
    public void normalize(ToolDefinition definition, Tool tool) {
        super.normalize(definition, tool);
        if (definition.supports(tool)) {
            tool.setCooldown(definition.getCooldown());
            tool.setDigPattern(definition.getDigPattern());
        }
    }

}
