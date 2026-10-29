package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeFactory;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.random.IntRange;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.range.StatRangeSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EggServiceTest {

    private EggService eggService;

    @BeforeEach
    void setUp() {
        GameObjectConfig config = () -> List.of(
                bee("common-bee", Rarity.COMMON),
                bee("rare-bee", Rarity.RARE));
        @SuppressWarnings("unchecked")
        ConfigSupplier<GameObjectConfig> supplier = mock(ConfigSupplier.class);
        when(supplier.get()).thenReturn(config);

        GameObjectService gameObjectService = new GameObjectService();
        gameObjectService.registerFactory(new BeeFactory(mock(StatService.class)));
        gameObjectService.registerConfig(supplier);
        eggService = new EggService(gameObjectService);
    }

    @Test
    void specificEggHatchesNamedBee() {
        SpecificBeeEgg egg = new SpecificBeeEgg();
        egg.setBeeName("rare-bee");

        Bee bee = eggService.hatch(egg);

        assertEquals("rare-bee", bee.getName());
        assertEquals(Rarity.RARE, bee.getRarity());
    }

    @Test
    void specificEggWithUnknownBeeFails() {
        SpecificBeeEgg egg = new SpecificBeeEgg();
        egg.setBeeName("missing-bee");

        assertThrows(IllegalStateException.class, () -> eggService.hatch(egg));
    }

    @Test
    void randomEggHatchesBeeOfOnlyPossibleRarity() {
        RandomBeeEgg egg = randomEgg(Map.of(Rarity.RARE, 1.0));

        for (int i = 0; i < 50; i++) {
            assertEquals(Rarity.RARE, eggService.hatch(egg).getRarity());
        }
    }

    @Test
    void randomEggSkipsRaritiesWithoutBees() {
        RandomBeeEgg egg = randomEgg(Map.of(Rarity.MYTHIC, 1.0, Rarity.COMMON, 0.1));

        for (int i = 0; i < 50; i++) {
            assertEquals("common-bee", eggService.hatch(egg).getName());
        }
    }

    @Test
    void randomEggWithoutMatchingBeesFails() {
        RandomBeeEgg egg = randomEgg(Map.of(Rarity.SECRET, 1.0));

        assertThrows(IllegalStateException.class, () -> eggService.hatch(egg));
    }

    private static BeeDefinition bee(String name, Rarity rarity) {
        BeeDefinition definition = new BeeDefinition();
        definition.setName(name);
        definition.setDisplayName(name);
        definition.setRarity(rarity);
        definition.setStats(noStats());
        return definition;
    }

    private static StatRangeSet noStats() {
        StatRangeSet stats = new StatRangeSet();
        stats.setCount(new IntRange());
        stats.setStats(Set.of());
        return stats;
    }

    private static RandomBeeEgg randomEgg(Map<Rarity, Double> probabilities) {
        RandomBeeEgg egg = new RandomBeeEgg();
        egg.setName("random-egg");
        egg.setBeeProbabilities(new EnumMap<>(probabilities));
        return egg;
    }

}
