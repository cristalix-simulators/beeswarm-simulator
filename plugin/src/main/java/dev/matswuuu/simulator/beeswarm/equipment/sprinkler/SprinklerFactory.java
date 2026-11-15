package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentFactory;
import dev.matswuuu.simulator.beeswarm.equipment.sprinkler.config.SprinklerDefinition;

public class SprinklerFactory extends EquipmentFactory<SprinklerDefinition, Sprinkler> {

    @Override
    public Class<?> getDefinitionType() {
        return SprinklerDefinition.class;
    }

    @Override
    protected Sprinkler newEquipment() {
        return new Sprinkler();
    }

    @Override
    public void normalize(SprinklerDefinition definition, Sprinkler sprinkler) {
        super.normalize(definition, sprinkler);
        if (definition.supports(sprinkler)) {
            sprinkler.setModelDisplay(definition.getModelDisplay());
            sprinkler.setRadius(definition.getRadius());
            sprinkler.setUsageInterval(definition.getUsageInterval());
            sprinkler.setCount(definition.getCount());
        }
    }

}
