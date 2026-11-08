package dev.matswuuu.simulator.beeswarm.antpass;

import dev.matswuuu.simulator.beeswarm.antpass.config.AntPassDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class AntPassFactory implements GameObjectFactory<AntPassDefinition, AntPass> {

    @Override
    public Class<?> getDefinitionType() {
        return AntPassDefinition.class;
    }

    @Override
    public AntPass create(AntPassDefinition definition) {
        AntPass antPass = new AntPass();
        antPass.setName(definition.getName());
        antPass.setQuantity(new BigNumber(0));
        normalize(definition, antPass);
        return antPass;
    }

    @Override
    public void normalize(AntPassDefinition definition, AntPass antPass) {
        if (definition.supports(antPass)) {
            antPass.setDisplayName(definition.getDisplayName());
            antPass.setDescription(definition.getDescription());
            antPass.setTextureDisplay(definition.getTextureDisplay());
        }
    }

}
