package dev.matswuuu.simulator.beeswarm.treat;

import dev.matswuuu.simulator.beeswarm.treat.config.TreatDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class TreatFactory implements GameObjectFactory<TreatDefinition, Treat> {

    @Override
    public Class<?> getDefinitionType() {
        return TreatDefinition.class;
    }

    @Override
    public Treat create(TreatDefinition definition) {
        Treat treat = new Treat();
        treat.setName(definition.getName());
        treat.setQuantity(new BigNumber(0));
        normalize(definition, treat);
        return treat;
    }

    @Override
    public void normalize(TreatDefinition definition, Treat treat) {
        if (definition.supports(treat)) {
            treat.setDisplayName(definition.getDisplayName());
            treat.setDescription(definition.getDescription());
            treat.setTextureDisplay(definition.getTextureDisplay());
            treat.setXp(definition.getXp());
        }
    }

}
