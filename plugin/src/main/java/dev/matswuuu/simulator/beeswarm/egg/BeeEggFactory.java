package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.egg.config.BeeEggDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;

public abstract class BeeEggFactory<P extends BeeEggDefinition, T extends BeeEgg>
        implements GameObjectFactory<P, T> {

    protected abstract T newEgg();

    @Override
    public T create(P definition) {
        T egg = newEgg();
        egg.setName(definition.getName());
        normalize(definition, egg);
        return egg;
    }

    @Override
    public void normalize(P definition, T egg) {
        if (definition.supports(egg)) {
            egg.setDisplayName(definition.getDisplayName());
            egg.setDescription(definition.getDescription());
            egg.setTextureDisplay(definition.getTextureDisplay());
        }
    }

}
