package dev.matswuuu.simulator.beeswarm.gumdrop;

import dev.matswuuu.simulator.beeswarm.gumdrop.config.GumdropDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;

public class GumdropFactory implements GameObjectFactory<GumdropDefinition, Gumdrop> {

    @Override
    public Class<?> getDefinitionType() {
        return GumdropDefinition.class;
    }

    @Override
    public Gumdrop create(GumdropDefinition definition) {
        Gumdrop gumdrop = new Gumdrop();
        gumdrop.setName(definition.getName());
        gumdrop.setQuantity(new BigNumber(0));
        normalize(definition, gumdrop);
        return gumdrop;
    }

    @Override
    public void normalize(GumdropDefinition definition, Gumdrop gumdrop) {
        if (definition.supports(gumdrop)) {
            gumdrop.setDisplayName(definition.getDisplayName());
            gumdrop.setDescription(definition.getDescription());
            gumdrop.setTextureDisplay(definition.getTextureDisplay());
            gumdrop.setCount(definition.getCount());
            gumdrop.setSpreadRadius(definition.getSpreadRadius());
            gumdrop.setBlobRadius(definition.getBlobRadius());
            gumdrop.setGooDuration(definition.getGooDuration());
            gumdrop.setFallHeight(definition.getFallHeight());
            gumdrop.setFallTime(definition.getFallTime());
            gumdrop.setDropInterval(definition.getDropInterval());
            gumdrop.setTextures(definition.getTextures().stream()
                    .map(Enum::name)
                    .toList());
            gumdrop.setSize(definition.getSize());
            gumdrop.setSplashParticle(definition.getSplashParticle().name());
        }
    }

}
