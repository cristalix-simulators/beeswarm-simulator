package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.simulator.beeswarm.instantconverter.config.InstantConverterDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class InstantConverterFactory implements GameObjectFactory<InstantConverterDefinition, InstantConverter> {

    @Override
    public Class<?> getDefinitionType() {
        return InstantConverterDefinition.class;
    }

    @Override
    public InstantConverter create(InstantConverterDefinition definition) {
        InstantConverter instantConverter = new InstantConverter();
        instantConverter.setName(definition.getName());
        instantConverter.setQuantity(new BigNumber(0));
        normalize(definition, instantConverter);
        return instantConverter;
    }

    @Override
    public void normalize(InstantConverterDefinition definition, InstantConverter instantConverter) {
        if (definition.supports(instantConverter)) {
            instantConverter.setDisplayName(definition.getDisplayName());
            instantConverter.setDescription(definition.getDescription());
            instantConverter.setTextureDisplay(definition.getTextureDisplay());
        }
    }

}
