package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.RandomUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EggService {

    private final GameObjectService gameObjectService;

    public EggService(GameObjectService gameObjectService) {
        this.gameObjectService = gameObjectService;
    }

    public Bee hatch(BeeEgg egg) {
        BeeDefinition definition = switch (egg) {
            case SpecificBeeEgg specificEgg -> requireBeeDefinition(specificEgg.getBeeName());
            case RandomBeeEgg randomEgg -> pickBeeDefinition(randomEgg);
            default -> throw new IllegalArgumentException(
                    "Unsupported bee egg type: %s".formatted(egg.getClass().getName()));
        };
        return gameObjectService.create(definition);
    }

    private BeeDefinition requireBeeDefinition(String beeName) {
        GameObjectDefinition<?> definition = gameObjectService.requireDefinition(beeName);
        if (!(definition instanceof BeeDefinition beeDefinition)) {
            throw new IllegalStateException("Definition is not a bee: %s".formatted(beeName));
        }
        return beeDefinition;
    }

    private BeeDefinition pickBeeDefinition(RandomBeeEgg egg) {
        Map<Rarity, List<BeeDefinition>> beesByRarity = gameObjectService.getAllDefinitions(BeeDefinition.class)
                .stream()
                .collect(Collectors.groupingBy(BeeDefinition::getRarity));

        // Rarities without any configured bee are skipped so the remaining weights still apply.
        Map<Rarity, Double> probabilities = new EnumMap<>(Rarity.class);
        egg.getBeeProbabilities().forEach((rarity, probability) -> {
            if (beesByRarity.containsKey(rarity)) {
                probabilities.put(rarity, probability);
            }
        });
        if (probabilities.isEmpty()) {
            throw new IllegalStateException("No bees match the rarities of egg: %s".formatted(egg.getName()));
        }

        Rarity rarity = new WeightedRandomPicker<>(probabilities).pick();
        return RandomUtils.choice(beesByRarity.get(rarity));
    }

}
