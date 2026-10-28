package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.simulator.beeswarm.royaljelly.config.RoyalJellyDefinition;
import dev.matswuuu.simulator.game.GameObjectFactory;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;

import java.util.EnumMap;
import java.util.Map;

public class RoyalJellyFactory implements GameObjectFactory<RoyalJellyDefinition, RoyalJelly> {

    @Override
    public Class<?> getDefinitionType() {
        return RoyalJellyDefinition.class;
    }

    @Override
    public RoyalJelly create(RoyalJellyDefinition definition) {
        RoyalJelly royalJelly = new RoyalJelly();
        royalJelly.setName(definition.getName());
        royalJelly.setQuantity(new BigNumber(0));
        normalize(definition, royalJelly);
        return royalJelly;
    }

    @Override
    public void normalize(RoyalJellyDefinition definition, RoyalJelly royalJelly) {
        if (definition.supports(royalJelly)) {
            royalJelly.setDisplayName(definition.getDisplayName());
            royalJelly.setDescription(definition.getDescription());
            royalJelly.setTextureDisplay(definition.getTextureDisplay());
            Map<Rarity, Double> probabilities = new EnumMap<>(Rarity.class);
            probabilities.putAll(definition.getProbabilities());
            royalJelly.setProbabilities(probabilities);
        }
    }

}
