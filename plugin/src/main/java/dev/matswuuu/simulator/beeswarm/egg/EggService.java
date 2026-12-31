package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectDefinition;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.RandomUtils;
import dev.matswuuu.simulator.util.WeightedRandomPicker;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EggService {

    private final BeeSwarmPlayerService playerService;
    private final GameObjectService gameObjectService;

    public EggService(BeeSwarmPlayerService playerService, GameObjectService gameObjectService) {
        this.playerService = playerService;
        this.gameObjectService = gameObjectService;
    }

    /**
     * Hatches one egg from the player's inventory into one of the player's hive slots, replacing
     * the bee that was there.
     *
     * Nothing changes and {@code false} is returned when the stack holds less than one egg.
     *
     * @param simulatorPlayer the player applying the egg
     * @param slot            the hive slot that receives the hatched bee
     * @param egg             the egg stack from the player's inventory
     * @return whether the egg was hatched
     */
    public boolean applyEgg(BeeSwarmPlayer simulatorPlayer, HiveSlot slot, BeeEgg egg) {
        if (egg.getQuantity().lessThan(1)) {
            return false;
        }

        Bee bee = hatch(egg);
        slot.setBee(bee);
        playerService.takeItem(simulatorPlayer, egg, new BigNumber(1));
        return true;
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
