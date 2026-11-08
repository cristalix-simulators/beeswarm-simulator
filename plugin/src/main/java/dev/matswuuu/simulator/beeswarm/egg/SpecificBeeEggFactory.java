package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.egg.config.SpecificBeeEggDefinition;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;

import java.util.Optional;

public class SpecificBeeEggFactory extends BeeEggFactory<SpecificBeeEggDefinition, SpecificBeeEgg> {

    private final GameObjectService gameObjectService;

    public SpecificBeeEggFactory(GameObjectService gameObjectService) {
        this.gameObjectService = gameObjectService;
    }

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
            BeeDefinition beeDefinition = gameObjectService.requireDefinition(definition.getBeeName());
            egg.setBeeDisplayName(beeDefinition.getDisplayName());
            egg.setRarity(beeDefinition.getRarity());
        }
    }

}
