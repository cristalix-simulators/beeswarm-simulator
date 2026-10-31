package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.egg.config.SpecificBeeEggDefinition;

public class SpecificBeeEggFactory extends BeeEggFactory<SpecificBeeEggDefinition, SpecificBeeEgg> {

    @Override
    public Class<?> getDefinitionType() {
        return SpecificBeeEggDefinition.class;
    }

    @Override
    protected SpecificBeeEgg newEgg() {
        return new SpecificBeeEgg();
    }

    @Override
    public void normalize(SpecificBeeEggDefinition definition, SpecificBeeEgg egg) {
        super.normalize(definition, egg);
        if (definition.supports(egg)) {
            egg.setBeeName(definition.getBeeName());
        }
    }

}
