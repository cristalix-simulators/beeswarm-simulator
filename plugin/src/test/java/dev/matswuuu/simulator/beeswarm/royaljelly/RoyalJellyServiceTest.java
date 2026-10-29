package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.bee.BeeFactory;
import dev.matswuuu.simulator.beeswarm.bee.config.BeeDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectConfig;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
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
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RoyalJellyServiceTest {

    private RoyalJellyService royalJellyService;
    private BeeSwarmPlayer player;
    private HiveSlot slot;
    private Bee bee;

    @BeforeEach
    void setUp() {
        GameObject.REGISTRY.registerSubtype(RoyalJelly.TYPE, RoyalJelly.class);

        GameObjectConfig config = () -> List.of(
                beeDefinition("common-bee", Rarity.COMMON),
                beeDefinition("rare-bee", Rarity.RARE),
                beeDefinition("epic-bee", Rarity.EPIC));
        @SuppressWarnings("unchecked")
        ConfigSupplier<GameObjectConfig> supplier = mock(ConfigSupplier.class);
        when(supplier.get()).thenReturn(config);

        GameObjectService gameObjectService = new GameObjectService();
        gameObjectService.registerFactory(new BeeFactory(mock(StatService.class)));
        gameObjectService.registerConfig(supplier);
        royalJellyService = new RoyalJellyService(new BeeSwarmPlayerService(null, null), gameObjectService);

        player = new BeeSwarmPlayer(UUID.randomUUID());
        bee = new Bee();
        bee.setName("common-bee");
        bee.setRarity(Rarity.COMMON);
        bee.setXp(new BigNumber(42));
        slot = new HiveSlot();
        slot.setBee(bee);
        player.getHiveSlots().put(0, slot);
    }

    @Test
    void rollingReplacesBeeKeepingXpAndTakesJelly() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 3);

        assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(1)));

        assertEquals("rare-bee", slot.getBee().getName());
        assertEquals(new BigNumber(42), slot.getBee().getXp());
        assertEquals(new BigNumber(2), jelly.getQuantity());
    }

    @Test
    void withoutRequiredRarityEveryJellyIsSpent() {
        RoyalJelly jelly = jelly(Map.of(Rarity.EPIC, 1.0), 5);

        assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(3)));

        assertEquals(new BigNumber(2), jelly.getQuantity());
    }

    @Test
    void rollingStopsOnceRequiredRarityIsReached() {
        RoyalJelly jelly = jelly(Map.of(Rarity.EPIC, 1.0), 5);

        assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(Rarity.RARE), new BigNumber(3)));

        assertEquals(Rarity.EPIC, slot.getBee().getRarity());
        assertEquals(new BigNumber(4), jelly.getQuantity());
    }

    @Test
    void rollingContinuesBelowRequiredRarity() {
        RoyalJelly jelly = jelly(Map.of(Rarity.COMMON, 1.0), 5);

        assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(Rarity.EPIC), new BigNumber(3)));

        assertEquals(Rarity.COMMON, slot.getBee().getRarity());
        assertEquals(new BigNumber(2), jelly.getQuantity());
    }

    @Test
    void mixedOddsStopEarlyOnlyOnRequiredRarity() {
        for (int i = 0; i < 500; i++) {
            RoyalJelly jelly = jelly(Map.of(Rarity.COMMON, 0.6, Rarity.RARE, 0.3, Rarity.EPIC, 0.1), 10);

            assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(Rarity.RARE), new BigNumber(5)));

            long spent = 10 - jelly.getQuantity().toLong();
            assertTrue(spent >= 1 && spent <= 5);
            if (spent < 5) {
                assertTrue(slot.getBee().getRarity().compareTo(Rarity.RARE) >= 0);
            }
            if (slot.getBee().getRarity() == Rarity.COMMON) {
                assertEquals(5, spent);
            }
        }
    }

    @Test
    void averageJellySpentMatchesGeometricMean() {
        int runs = 5000;
        long totalSpent = 0;
        for (int i = 0; i < runs; i++) {
            RoyalJelly jelly = jelly(Map.of(Rarity.COMMON, 0.75, Rarity.EPIC, 0.25), 100_000);

            royalJellyService.rollJelly(player, slot, jelly, settings(Rarity.EPIC), new BigNumber(100_000));

            totalSpent += 100_000 - jelly.getQuantity().toLong();
        }

        assertEquals(4.0, (double) totalSpent / runs, 0.4);
    }

    @Test
    void spendingWholeStackRemovesJelly() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);

        assertTrue(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(2.9)));

        assertFalse(player.getInventory().getItems(RoyalJelly.class).contains(jelly));
    }

    @Test
    void nonPositiveQuantityIsRejected() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);

        assertFalse(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(0.5)));
        assertFalse(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(-1)));

        assertUnchanged(jelly, 2);
    }

    @Test
    void insufficientJellyIsRejected() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);

        assertFalse(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(3)));

        assertUnchanged(jelly, 2);
    }

    @Test
    void emptySlotIsRejected() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);
        slot.setBee(null);

        assertFalse(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(1)));

        assertEquals(new BigNumber(2), jelly.getQuantity());
    }

    @Test
    void foreignSlotIsRejected() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);
        HiveSlot foreign = new HiveSlot();
        foreign.setBee(bee);

        assertFalse(royalJellyService.rollJelly(player, foreign, jelly, settings(null), new BigNumber(1)));

        assertUnchanged(jelly, 2);
    }

    @Test
    void jellyOutsideInventoryIsRejected() {
        RoyalJelly jelly = jelly(Map.of(Rarity.RARE, 1.0), 2);
        player.getInventory().getItems().clear();

        assertFalse(royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(1)));

        assertUnchanged(jelly, 2);
    }

    @Test
    void jellyWithoutMatchingBeesFails() {
        RoyalJelly jelly = jelly(Map.of(Rarity.SECRET, 1.0), 2);

        assertThrows(IllegalStateException.class,
                () -> royalJellyService.rollJelly(player, slot, jelly, settings(null), new BigNumber(1)));
    }

    private void assertUnchanged(RoyalJelly jelly, double quantity) {
        assertSame(bee, slot.getBee());
        assertEquals(new BigNumber(quantity), jelly.getQuantity());
    }

    private RoyalJelly jelly(Map<Rarity, Double> probabilities, double quantity) {
        RoyalJelly jelly = new RoyalJelly();
        jelly.setName("royal-jelly");
        jelly.setProbabilities(new EnumMap<>(probabilities));
        jelly.setQuantity(new BigNumber(quantity));
        player.getInventory().getItems().put(SimulatorPlayerInventory.OTHER, jelly);
        return jelly;
    }

    private static RoyalJellyRollSettings settings(Rarity requiredRarity) {
        RoyalJellyRollSettings settings = new RoyalJellyRollSettings();
        settings.setRequiredRarity(requiredRarity);
        return settings;
    }

    private static BeeDefinition beeDefinition(String name, Rarity rarity) {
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

}
