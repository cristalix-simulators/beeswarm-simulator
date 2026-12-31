package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.egg.config.RandomBeeEggDefinition;
import dev.matswuuu.simulator.rare.Rarity;

import java.util.EnumMap;
import java.util.Map;

public class RandomBeeEggFactory extends BeeEggFactory<RandomBeeEggDefinition, RandomBeeEgg> {

    @Override
    public Class<?> getDefinitionType() {
        return RandomBeeEggDefinition.class;
    }

    @Override
    protected RandomBeeEgg newEgg() {
        return new RandomBeeEgg();
    }

    @Override
    public void normalize(RandomBeeEggDefinition definition, RandomBeeEgg egg) {
        super.normalize(definition, egg);
        if (definition.supports(egg)) {
            Map<Rarity, Double> probabilities = new EnumMap<>(Rarity.class);
            probabilities.putAll(definition.getBeeProbabilities());
            egg.setBeeProbabilities(probabilities);
        }
    }

}
