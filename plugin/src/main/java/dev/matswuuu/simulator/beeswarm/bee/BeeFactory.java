package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class BeeFactory implements GameObjectFactory<BeeDefinition, Bee> {

    @Override
    public Class<?> getDefinitionType() {
        return BeeDefinition.class;
    }

    @Override
    public Bee create(BeeDefinition definition) {
        Bee bee = new Bee();
        bee.setName(definition.getName());
        bee.setXp(BigNumber.ZERO);
        normalize(definition, bee);
        return bee;
    }

    @Override
    public void normalize(BeeDefinition definition, Bee bee) {
        if (definition.supports(bee)) {
            bee.setDisplayName(definition.getDisplayName());
            bee.setRarity(definition.getRarity());
            bee.setConversionAmount(definition.getConversionAmount());
        }
    }

}
