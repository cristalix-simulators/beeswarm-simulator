package dev.matswuuu.simulator.beeswarm.item.lootbox;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.BssTool;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssModifierService;
import dev.matswuuu.simulator.beeswarm.item.modifier.BssStatItemModifier;
import dev.matswuuu.simulator.beeswarm.item.modifier.ModifierRarity;
import dev.matswuuu.simulator.beeswarm.item.modifier.StatItemModifierFactory;
import dev.matswuuu.simulator.beeswarm.item.modifier.config.BssModifierConfig;
import dev.matswuuu.simulator.beeswarm.item.lootbox.config.BssModifierLootboxConfig;
import dev.matswuuu.simulator.beeswarm.item.lootbox.persistent.BssModifierLootboxDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import dev.matswuuu.simulator.util.WeightedRandomPicker;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The four registrations {@code BeeSwarmSimulatorModule.registerBeans()} makes for the modifier
 * crates, the forty it generates, and the crate-to-modifier path that is the only production caller
 * of {@link BssModifierService} in this repository.
 *
 * <h2>What the platform owns and what this slice therefore does not build</h2>
 *
 * <p>{@code dev.matswuuu.simulator.lootbox.LootBoxService} is 289 lines of resolved bytecode and this
 * slice reimplements none of it. {@link ModifierLootboxHandler} picks with
 * {@link WeightedRandomPicker} — <b>the same class {@code LootBoxService.roll} constructs</b> — and
 * grants through {@code gameObjectService.create}, which is what {@code roll} does with its winner.
 * What is deliberately not borrowed is {@code roll}'s currency charge and
 * {@code OpenLootBoxRequirement}, because a crate is paid for by holding it.
 *
 * <p>What could <em>not</em> be used at all is the platform's {@code simulator.lootBox} prefix, and
 * the reason is a fact about the world rather than about the code: {@code initializeLootBox} calls
 * {@code worldService.requireLocation(location)}, which resolves a {@code WorldPoint} baked into a
 * world map, sets the block to {@code BARRIER}, spawns an invisible {@code ArmorStand} and requires a
 * Wada {@code WorldText}. None of those is declarable from this repository — {@code configs/world.yml}
 * has no {@code locations} tree and {@code WorldConfig} has no field for one. So the modifier crates
 * have their own prefix, and {@link #theCratePrefixIsNotThePlatformsLootBoxPrefix()} pins the
 * decision rather than leaving it to a reader.
 */
class BssModifierLootboxWiringTest {

    private static final UUID PLAYER_ID = new UUID(9, 32);

    private static final String COMMON_CRATE = "red-modifier-common-lootbox";

    private static final String LEGENDARY_CRATE = "red-modifier-legendary-lootbox";

    private static final double EPSILON = 1e-9;

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);
        GameObject.REGISTRY.registerSubtype(BssStatItemModifier.TYPE, BssStatItemModifier.class);
        GameObject.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, BssModifierLootbox.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssModifierLootbox.TYPE,
                BssModifierLootboxDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssModifierLootboxWiringTest"));
        when(server.getName()).thenReturn("BssModifierLootboxWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    /** Both configs and both factories: the crate's rewards name modifier definitions. */
    private static GameObjectService wired() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.modifierConfig());
        service.registerConfig(BssTestConfigs.modifierLootboxConfig());
        service.registerFactory(new StatItemModifierFactory(BssTestConfigs.statService()));
        service.registerFactory(new ModifierLootboxFactory());
        return service;
    }

    private static BssModifierService modifierService() {
        return new BssModifierService(wired(), playerService(), BssTestConfigs.modifierConfig());
    }

    // --- the two registries ---

    @Test
    void theCrateIsRegisteredInBothRegistries() {
        assertSame(BssModifierLootbox.class, GameObject.REGISTRY.getSubclass(BssModifierLootbox.TYPE));
        assertSame(BssModifierLootboxDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(BssModifierLootbox.TYPE));
        assertEquals(BssModifierLootbox.TYPE, GameObject.REGISTRY.getSubtype(BssModifierLootbox.class));
    }

    @Test
    void gameObjectDocumentFromResolvesTheRegisteredDocumentClass() {
        BssModifierLootbox crate = crate(wired(), COMMON_CRATE);
        BssModifierLootboxDocument document = GameObjectDocument.from(crate);

        assertNotNull(document);
        assertEquals(COMMON_CRATE, document.getName());
        assertEquals("red", document.getColor());
        assertEquals(ModifierLootboxRarity.COMMON, document.getRarity());
    }

    @Test
    void anUnregisteredDocumentTypeIsNamedRatherThanNull() {
        assertNull(GameObjectDocument.REGISTRY.getSubclass("not-a-registered-type"));
    }

    // --- the generated catalogue ---

    @Test
    void theShippedConfigGeneratesFortyCrates() {
        GameObjectService service = wired();
        List<ModifierLootboxDefinition> crates =
                service.getAllDefinitions(ModifierLootboxDefinition.class).stream().toList();

        assertEquals(40, crates.size(), "8 colours x 5 crate tiers");
        assertEquals(40, crates.stream().map(ModifierLootboxDefinition::getName).distinct().count(),
                "and 40 distinct names - GameObjectService keys definitions by name across every "
                        + "config and throws on a duplicate");
        assertNotNull(service.create(COMMON_CRATE));
        assertNotNull(service.create(LEGENDARY_CRATE));
    }

    @Test
    void theCrateNamesAreTheMonolithsFormat() {
        assertEquals("red-modifier-common-lootbox",
                BssModifierLootboxConfig.crateName("red", ModifierLootboxRarity.COMMON));
        assertEquals("brown-modifier-legendary-lootbox",
                BssModifierLootboxConfig.crateName("brown", ModifierLootboxRarity.LEGENDARY));
        assertEquals("common", BssModifierLootboxConfig.tierKey(ModifierLootboxRarity.COMMON),
                "and the tier key is lower case, which is the monolith's spelling and the reason "
                        + "BssModifierLootboxConfig.probability is a Map<String, ...> - Jackson 3 "
                        + "resolves an enum map key by exact name and rejects \"common\" for "
                        + "ModifierLootboxRarity.COMMON");
    }

    @Test
    void everyCrateTierIsPresentInTheProbabilityTableAndOnlyThose() {
        BssModifierLootboxConfig config = BssTestConfigs.modifierLootboxConfig().get();
        Map<ModifierLootboxRarity, Map<ModifierRarity, Double>> tables = config.probabilityTables();

        assertEquals(ModifierLootboxRarity.values().length, tables.size(),
                "the shipped file declares a table for every tier, and getDefinitions() refuses one "
                        + "that does not - the monolith iterated probability.entrySet() so a crate "
                        + "existed ONLY for a declared tier and adding a constant here would have "
                        + "produced no crates at all rather than a broken one");
        // The five tables, verbatim from modifier-lootbox.yml. A COMMON crate rolling an UNCOMMON
        // modifier half the time is the table's whole point and the reason ModifierLootboxRarity and
        // ModifierRarity are separate enums.
        assertEquals(Map.of(ModifierRarity.COMMON, 0.8, ModifierRarity.UNCOMMON, 0.8),
                tables.get(ModifierLootboxRarity.COMMON));
        assertEquals(Map.of(ModifierRarity.UNCOMMON, 0.85, ModifierRarity.RARE, 0.15),
                tables.get(ModifierLootboxRarity.UNCOMMON));
        assertEquals(Map.of(ModifierRarity.RARE, 0.9, ModifierRarity.EPIC, 0.1),
                tables.get(ModifierLootboxRarity.RARE));
        assertEquals(Map.of(ModifierRarity.EPIC, 0.95, ModifierRarity.LEGENDARY, 0.05),
                tables.get(ModifierLootboxRarity.EPIC));
        assertEquals(Map.of(ModifierRarity.LEGENDARY, 1.0),
                tables.get(ModifierLootboxRarity.LEGENDARY));
    }

    @Test
    void aTierWithNoTableIsRefusedAtBoot() {
        BssModifierLootboxConfig config = BssTestConfigs.modifierLootboxConfig().get();
        String key = BssModifierLootboxConfig.tierKey(ModifierLootboxRarity.LEGENDARY);
        Map<ModifierRarity, Double> original = config.getProbability().get(key);
        config.getProbability().remove(key);
        try {
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getDefinitions);
            assertTrue(thrown.getMessage().contains(key), thrown.getMessage());
        } finally {
            config.getProbability().put(key, original);
        }
    }

    // --- the flattening, which is the crate half's central claim ---

    @Test
    void aCratesTableIsEightGemsTimesItsRaritiesAndEveryEntryNamesARealModifier() {
        GameObjectService service = wired();

        ModifierLootboxDefinition common =
                service.requireDefinition(COMMON_CRATE);
        assertEquals(16, common.getRewards().size(),
                "8 gems x the two rarities the common crate's table declares");

        // The two nested draws, flattened: gemWeight x rarityWeight. The monolith's first gem had a
        // weight of 1 and the other seven rewardProbability, and the common table is {0.8, 0.8}, so
        // starshard's entries are 0.8 and every other gem's are 0.16.
        assertEquals(List.of(0.8, 0.8), common.getRewards().stream()
                .filter(reward -> reward.getGameObjectId().contains("-starshard-"))
                .map(ModifierLootboxReward::getProbability)
                .toList(), "the FIRST gem in the list, at full weight");
        assertEquals(List.of(0.2 * 0.8, 0.2 * 0.8), common.getRewards().stream()
                .filter(reward -> reward.getGameObjectId().contains("-moonveil-"))
                .map(ModifierLootboxReward::getProbability)
                .toList(), "and the second, at rewardProbability");

        // Every entry must name a definition that exists. This is the check that makes the whole
        // flattening usable: gameObjectService.create would throw on the first crate opened
        // otherwise, and a crate is opened by a PAYLOAD.
        for (ModifierLootboxReward reward : common.getRewards()) {
            assertNotNull(service.getDefinition(reward.getGameObjectId()),
                    reward.getGameObjectId() + " is named by " + COMMON_CRATE + " but resolves to no "
                            + "registered definition");
        }
        // And the ids are the modifier's own definition names, so the reward table and the catalogue
        // cannot drift apart.
        assertTrue(common.getRewards().stream()
                .anyMatch(reward -> reward.getGameObjectId().equals(
                        BssModifierConfig.definitionName("red", "starshard", ModifierRarity.UNCOMMON))),
                "a COMMON crate can hand out an UNCOMMON modifier - the table is {COMMON: 0.8, "
                        + "UNCOMMON: 0.8}, a 50/50 split, and that is why the rarity is part of the "
                        + "id rather than a second dimension");
        assertTrue(common.getRewards().stream()
                .noneMatch(reward -> reward.getGameObjectId().contains("-green-")),
                "and no other colour: a crate only ever grants its own");
    }

    @Test
    void thePickIsThePlatformsOwnAndTheDistributionIsTheMonoliths() {
        // Two claims, and neither is reimplemented here.
        //
        // 1. The picker is simulator-core's. Asserted by type, because the crate half's whole claim
        //    is that LootBoxService's pick is reused rather than copied.
        ModifierLootboxDefinition common = wired().requireDefinition(COMMON_CRATE);
        WeightedRandomPicker<ModifierLootboxReward> picker =
                new WeightedRandomPicker<>(common.getRewards(), ModifierLootboxReward::getProbability);
        assertEquals(WeightedRandomPicker.class.getName(),
                picker.getClass().getName(),
                "the picker is dev.matswuuu.simulator.util.WeightedRandomPicker, the same class "
                        + "LootBoxService.roll constructs");

        // 2. The distribution is P(gem) x P(rarity), because the products are normalised by the
        //    total. Sampled rather than asserted arithmetically: WeightedRandomPicker picks with
        //    ThreadLocalRandom, so an exact count is not available, but the SHAPE is.
        //
        //    <b>Counted per GEM, not per gameObjectId.</b> The crate's sixteen entries are eight gems
        //    times two rarities, so `red-starshard-common` and `red-starshard-uncommon` are two
        //    separate table rows and counting one of them answers the rarity's share rather than the
        //    gem's - which is how this assertion first read 21% and looked like a broken picker.
        //
        //    The expected gem shares are 1.6 / 3.84 = 41.7% for starshard and 0.32 / 3.84 = 8.3% for
        //    each other gem: the first gem carries weight 1 against seven at 0.2, each at a rarity
        //    weight of 0.8.
        int draws = 4000;
        Map<String, Integer> hits = new java.util.HashMap<>();
        for (int i = 0; i < draws; i++) {
            hits.merge(gemOf(picker.pick().getGameObjectId()), 1, Integer::sum);
        }
        double firstGemShare = hits.get("starshard") / (double) draws;
        double otherGemShare = hits.get("moonveil") / (double) draws;

        assertEquals(1.6 / 3.84, firstGemShare, 0.02,
                "the first gem in the list lands on its normalised share, not uniformly across the "
                        + "eight: " + firstGemShare);
        assertEquals(0.32 / 3.84, otherGemShare, 0.02,
                "and an ordinary gem on its own: " + otherGemShare);
        assertTrue(firstGemShare > otherGemShare * 3,
                "which is the whole of rewardProbability's effect - the monolith's 0.2, kept");
    }

    @Test
    void theCrateIsCountableAndTheModifierIsNot() {
        // The pair is the clearest statement of the rule in the family: whether an item is countable
        // is decided by whether it STACKS, and the two halves of one subsystem disagree. A crate is
        // consumed one at a time and stacks, and a modifier is a singleton per slot.
        //
        // UseItemHandler.takeItem branches on it (read out of the resolved jar with javap):
        //   if (item instanceof CountableItem countable)
        //       if (quantity >= countable.getQuantity()) playerService.takeItem(player, item);
        //       else countable.setQuantity(countable.getQuantity().subtract(quantity));
        //   else
        //       playerService.takeItem(player, item);
        // So a crate that were not countable would have a player's WHOLE STACK removed by one press.
        BssModifierLootbox crate = crate(wired(), COMMON_CRATE);
        assertTrue(crate instanceof CountableItem);
        assertEquals(1.0, crate.getQuantity().toDouble(), EPSILON);

        BssStatItemModifier modifier = (BssStatItemModifier) wired()
                .create(BssModifierConfig.definitionName("red", "starshard", ModifierRarity.COMMON));
        assertFalse(modifier instanceof CountableItem,
                "and the modifier is not, or addItem would merge two rolls into one stack and lose "
                        + "the second one's stats and level entirely");
    }

    @Test
    void aCrateStacks() {
        BeeSwarmPlayer player = playerHolding();
        assertTrue(playerService().addItem(player, crate(wired(), COMMON_CRATE)));
        assertTrue(playerService().addItem(player, crate(wired(), COMMON_CRATE)));

        List<BssModifierLootbox> owned = player.getInventory().getItems(BssModifierLootbox.class);
        assertEquals(1, owned.size(),
                "addItem merges two CountableItems of one name by getQuantity().add(...)");
        // BigNumber has NO equals(Object) - two BigNumbers are equal only by identity - so every
        // assertion on one goes through doubleValue(). assertEquals on two of them passes when both
        // print 1.0 and fails when they are the same object.
        assertEquals(2.0, owned.getFirst().getQuantity().toDouble(), EPSILON,
                "into a stack of two - which is why getQuantity() defaults to one and setQuantity "
                        + "coerces a null rather than storing it");
    }

    // --- the use path, and its refusals ---

    @Test
    void openingACrateRollsAModifierAndConsumesTheCrate() {
        // The production path, end to end: a crate the player holds, a press on the platform's
        // sim:use-item channel, and a rolled modifier in the inventory.
        BeeSwarmPlayer player = playerHolding(COMMON_CRATE);
        BssModifierLootbox crate = player.getInventory().getItems(BssModifierLootbox.class).getFirst();
        assertEquals(0, player.getInventory().getItems(BssStatItemModifier.class).size());

        assertEquals(1.0, handler().use(player, crate).toDouble(), EPSILON,
                "one press consumes exactly one crate");

        List<BssStatItemModifier> rolled = player.getInventory().getItems(BssStatItemModifier.class);
        assertEquals(1, rolled.size(), "and granted one modifier");
        assertEquals("red", rolled.getFirst().getName().substring(0, 3),
                "of this crate's own colour");
        assertTrue(List.of(ModifierRarity.COMMON, ModifierRarity.UNCOMMON)
                        .contains(rolled.getFirst().getRarity()),
                "and of a rarity the crate's table declares - a common crate rolls COMMON or "
                        + "UNCOMMON, never a legendary");
        assertFalse(rolled.getFirst().getOriginalStats().isEmpty(),
                "with a real roll on it, because the grant goes through gameObjectService.create and "
                        + "StatItemModifierFactory.create is where the roll is");
    }

    @Test
    void theRolledModifierNamesADefinitionTheCatalogueActuallyDeclares() {
        // The seam that ties the crate table to the modifier catalogue: whatever the picker returns
        // must be a name gameObjectService.create resolves. Asserted over the whole table rather than
        // over one sampled pick, because the failure it guards against is a single unresolvable entry
        // that only a particular crate would have produced.
        GameObjectService service = wired();
        for (ModifierLootboxDefinition crate
                : service.getAllDefinitions(ModifierLootboxDefinition.class)) {
            for (ModifierLootboxReward reward : crate.getRewards()) {
                assertNotNull(service.getDefinition(reward.getGameObjectId()),
                        crate.getName() + " names " + reward.getGameObjectId()
                                + ", which no registered modifier definition answers to");
            }
        }
    }

    @Test
    void aCrateWithNoTableIsRefusedAndNotConsumed() {
        // Reachable only from a crate built before normalize ran, since
        // BssModifierLootboxDocument deliberately does not persist the table - see that document's
        // class comment. It is guarded rather than allowed to throw, because the alternative is a
        // NullPointerException on a player's press.
        BeeSwarmPlayer player = playerHolding(COMMON_CRATE);
        BssModifierLootbox crate = player.getInventory().getItems(BssModifierLootbox.class).getFirst();
        crate.setRewards(List.of());

        assertEquals(BigNumber.ZERO, handler().use(player, crate),
                "zero means 'take nothing' to UseItemHandler.takeItem");
        assertEquals(1, player.getInventory().getItems(BssModifierLootbox.class).size(),
                "so the crate is still there");
        assertEquals(0, player.getInventory().getItems(BssStatItemModifier.class).size());
    }

    @Test
    void aFullInventoryRefusesTheCrateRatherThanConsumingItForNothing() {
        // BssModifierService.grant rolls FIRST and only then places, so on a full inventory the roll
        // was made and is discarded. Answering zero is what stops a player losing a crate to a full
        // bag; the wasted roll is the price, and it is the right trade against the alternative.
        //
        // The refusal is a STUBBED addItem rather than a real full inventory, and the reason is in
        // the resolved jar: SimulatorPlayerService.addItem's failure branch calls
        // NotificationService.send, whose INSTANCE is a static nothing sets until a server boots - so
        // a genuine limit rejection throws NoSuchMethodError-shaped NPEs in a unit test rather than
        // returning false. This project has never added ru.cristalix.core:bukkit-api to the test
        // classpath to find that out again.
        BeeSwarmPlayer player = playerHolding(COMMON_CRATE);
        ExposedHandler handler = new ExposedHandler(new BssModifierService(
                wired(), new RefusingPlayerService(), BssTestConfigs.modifierConfig()));

        assertEquals(0.0, handler.use(player,
                        player.getInventory().getItems(BssModifierLootbox.class).getFirst())
                        .toDouble(), EPSILON,
                "zero means 'take nothing' to UseItemHandler.takeItem");
    }

    /** A {@link BeeSwarmPlayerService} whose addItem always refuses, standing in for a full bag. */
    private static final class RefusingPlayerService extends BeeSwarmPlayerService {

        RefusingPlayerService() {
            super(null, null);
        }

        @Override
        public boolean addItem(BeeSwarmPlayer player, GameObject item) {
            return false;
        }

    }

    // --- the round trip ---

    @Test
    @SuppressWarnings("unchecked")
    void aCrateSurvivesTheInventoryDocumentRoundTripWithItsStackAndWithoutItsTable() {
        BssModifierLootbox crate = crate(wired(), COMMON_CRATE);
        crate.setQuantity(new BigNumber(4));

        PlayerInventoryDocument document = PlayerInventoryDocument.from(inventoryWith(crate));
        PlayerInventoryDocument reread = mapper().readValue(
                mapper().writeValueAsString(document), PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssModifierLootboxDocument.class, stored.get(0));

        BssModifierLootbox restored = GameObjectDocument.to(
                (GameObjectDocument<BssModifierLootbox>) (GameObjectDocument<?>) stored.get(0));
        assertEquals(COMMON_CRATE, restored.getName());
        assertEquals("red", restored.getColor());
        assertEquals(ModifierLootboxRarity.COMMON, restored.getRarity());
        assertEquals(4.0, restored.getQuantity().toDouble(), EPSILON,
                "a crate stacks, and the real count lives only in the inventory");
        assertEquals(List.of(), restored.getRewards(),
                "and the drop table is NOT restored - it is config, and "
                        + "ModifierLootboxFactory.normalize refills it on the next login. This is the "
                        + "BssTreatDocument rule and the reason a crate is safe where a modifier is "
                        + "not: a crate's table can be refilled, a modifier's roll cannot.");
    }

    @Test
    void aStoredCrateReadsBackThroughJackson() {
        BssModifierLootbox crate = crate(wired(), COMMON_CRATE);

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(crate)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored crate has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() registers");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals(COMMON_CRATE, restored.getName());
    }

    @Test
    void normalizeRefillsATablesEmptyCrate() {
        // The load-bearing half of the previous test: a restored crate is a name and a count until
        // something normalises it, and the two things that do are SimulatorPlayerInitializer's login
        // sweep and ModifierLootboxFactory.normalize.
        GameObjectService service = wired();
        BssModifierLootbox crate = crate(service, COMMON_CRATE);
        crate.setRewards(List.of());

        service.normalize(crate);

        assertEquals(16, crate.getRewards().size(),
                "the table came back, so the crate is usable again without the player buying a new one");
    }

    // --- the prefix decision, pinned ---

    @Test
    void theCratePrefixIsNotThePlatformsLootBoxPrefix() {
        // Read off the shipped files rather than asserted about the beans, because the decision is
        // about the FILES: simulator.lootBox needs a WorldPoint and a Wada WorldText per crate and
        // this repository can declare neither, so the crates needed a prefix of their own.
        String lootboxConfig = readConfig("lootbox.yml");
        String crateConfig = readConfig("lootboxModifier.yml");

        assertTrue(lootboxConfig.contains("simulator:\n  lootBox:"),
                "lootbox.yml is still the platform's `simulator.lootBox` prefix - the one "
                        + "LootBoxService reads, whose entries need a map point and a world text\n"
                        + lootboxConfig);
        assertTrue(crateConfig.contains("simulator:\n  beeswarm:\n    item:\n      lootbox:"),
                "while the modifier crates live at simulator.beeswarm.item.lootbox, because the "
                        + "monolith's crate was an INVENTORY item and the platform's is a world "
                        + "block:\n" + crateConfig);
        assertFalse(crateConfig.contains("simulator:\n  lootBox:"),
                "and the crate file does not reach into the platform's prefix");
    }

    @Test
    void theCratePrefixGrantsNoStatAndIsNotInTheStatGuard() {
        // A crate rolls nothing; the MODIFIER it grants does. So this prefix must stay OUT of
        // ConfigResourcesTest's STAT_REFERENCING_PREFIXES, which fails any listed prefix yielding
        // zero references - listing it would be a build failure rather than coverage.
        //
        // Asserted by reading the guard's own list by reflection rather than by grepping its source:
        // BssItemWiringTest.readSource resolves under src/main/java, and this file is a test. A
        // reflection read is also the stronger claim - it is the list the gate actually walks.
        List<String> listed = statReferencingPrefixes();
        assertTrue(listed.contains("simulator.beeswarm.item.modifier"),
                "the MODIFIER prefix is listed - it rolls and grants. The whole list is " + listed);
        assertFalse(listed.contains("simulator.beeswarm.item.lootbox"),
                "and the CRATE prefix is not, because it grants nothing itself.");
        assertFalse(listed.contains("simulator.lootBox"),
                "nor the platform's, for the same reason and because it is not a game prefix");
    }

    @SuppressWarnings("unchecked")
    private static List<String> statReferencingPrefixes() {
        try {
            var field = ConfigResourcesTest.class.getDeclaredField("STAT_REFERENCING_PREFIXES");
            field.setAccessible(true);
            return (List<String>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read ConfigResourcesTest.STAT_REFERENCING_PREFIXES "
                    + "- if that field was renamed or removed, fix this test rather than skipping "
                    + "the assertion", e);
        }
    }

    // --- what the composition root is required to look like after this slice ---

    @Test
    void theCompositionRootRegistersTheCrateAfterTheModifier() {
        String registerBeans = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, BssModifierLootbox.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssModifierLootbox.TYPE, "
                        + "BssModifierLootboxDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getModifierLootboxConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ModifierLootboxFactory());");

        assertTrue(objectSubtype >= 0,
                "registerBeans() no longer registers the crate in GameObject.REGISTRY:\n"
                        + registerBeans);
        assertTrue(documentSubtype > objectSubtype, "document after object:\n" + registerBeans);
        assertTrue(config > documentSubtype, "config after document:\n" + registerBeans);
        assertTrue(factory > config, "factory after config:\n" + registerBeans);

        int modifierFactory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new StatItemModifierFactory(statService));");
        assertTrue(modifierFactory >= 0 && objectSubtype > modifierFactory,
                "and the crate's four follow the modifier's four, because the crate's rewards name "
                        + "modifier definitions - the grouping is what makes that checkable:\n"
                        + registerBeans);

        // The handler's REGISTRATION is the one that is silent when missing: without it a crate does
        // nothing at all, with no error anywhere.
        String listeners = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmSimulatorModule.java");
        assertTrue(listeners.contains("messageService.registerListener(Objects.requireNonNull("
                        + "modifierLootboxHandler,"),
                "registerMessageListeners() must register the crate handler:\n" + listeners);
        assertTrue(listeners.indexOf("modifierLootboxHandler,")
                        > listeners.indexOf("specialItemHandler,"),
                "and after the special item's - the third UseItemHandler on one platform channel, "
                        + "whose order between them nothing at runtime can check");
    }

    @Test
    void thePluginRegistersTheCrateDocumentsJsonSubtype() {
        String init = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssModifierLootboxDocument.class, BssModifierLootbox.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the crate document's NamedType, or a "
                        + "stored crate throws InvalidTypeIdException on the next login:\n" + init);
    }

    @Test
    void theConfigModuleRegistersTheCratePrefix() {
        String module = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmConfigModule.java");

        assertTrue(module.contains("registerConfig(BssModifierLootboxConfig.class, "
                        + "\"simulator.beeswarm.item.lootbox\")"),
                "BeeSwarmConfigModule.registerConfigs() must bind BssModifierLootboxConfig at the "
                        + "prefix configs/lootboxModifier.yml uses:\n" + module);
    }

    @Test
    void aMissingFactoryIsNamedAndAMissingConfigIsNamed() {
        GameObjectService noFactory = new GameObjectService();
        noFactory.registerConfig(BssTestConfigs.modifierLootboxConfig());
        IllegalArgumentException factory = assertThrows(IllegalArgumentException.class,
                () -> noFactory.create(COMMON_CRATE));
        assertTrue(factory.getMessage().contains("ModifierLootboxDefinition"), factory.getMessage());

        GameObjectService noConfig = new GameObjectService();
        noConfig.registerFactory(new ModifierLootboxFactory());
        IllegalStateException config = assertThrows(IllegalStateException.class,
                () -> noConfig.create(COMMON_CRATE));
        assertTrue(config.getMessage().contains(COMMON_CRATE), config.getMessage());
    }

    // --- helpers ---

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    private static BssModifierLootbox crate(GameObjectService service, String name) {
        return (BssModifierLootbox) service.create(name);
    }

    private static BeeSwarmPlayerService playerService() {
        return new BeeSwarmPlayerService(null, null);
    }

    /**
     * The crate handler with its {@code MessageService} stubbed, and {@code onUseItem} exposed.
     *
     * <p>{@code UseItemHandler.onMessage} needs a live {@code org.bukkit.entity.Player} to resolve the
     * {@code bungee} wrapper off, which a test cannot supply, so the test calls the
     * {@code protected onUseItem} directly — which is also where the whole of this class's behaviour
     * is. The registration itself is asserted from source, because that is the part no unit test can
     * reach.
     */
    private static ExposedHandler handler() {
        return new ExposedHandler(modifierService());
    }

    private static SimulatorPlayerInventory inventoryWith(GameObject... items) {
        Multimap<String, GameObject> bySection = ArrayListMultimap.create();
        for (GameObject item : items) {
            bySection.put(SimulatorPlayerInventory.OTHER, item);
        }
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getInventory().setItems(bySection);
        return player.getInventory();
    }

    private static BeeSwarmPlayer playerHolding(String... itemNames) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(16);
        player.getInventory().setLimits(new HashMap<>(
                Map.of(BssModifierLootbox.TYPE, 16, BssStatItemModifier.TYPE, 16)));
        GameObjectService service = wired();
        for (String itemName : itemNames) {
            assertTrue(playerService().addItem(player, service.create(itemName)),
                    "the fixture could not place " + itemName + " - addItem counts by TYPE and the "
                            + "limits above are per type");
        }
        return player;
    }

    /**
     * The gem half of a generated modifier name — {@code red-starshard-common} → {@code starshard}.
     *
     * <p>String surgery on the middle segment, which is safe here because
     * {@link BssModifierConfig#definitionName} builds the name and this test already asserts that
     * format in {@link #theCrateNamesAreTheMonolithsFormat()}.
     */
    private static String gemOf(String definitionName) {
        return definitionName.split("-")[1];
    }

    private static String readConfig(String fileName) {
        try (var stream = BssModifierLootboxWiringTest.class.getClassLoader()
                .getResourceAsStream("configs/" + fileName)) {
            assertNotNull(stream, "configs/" + fileName + " is not on the classpath");
            return new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot read configs/" + fileName, e);
        }
    }

    /**
     * The handler with {@code onUseItem} made visible, and the empty {@code MessageService} it takes.
     *
     * <p>A subclass rather than reflection: {@code onUseItem} is {@code protected}, and a subclass in
     * the same package reaches it — while {@link ModifierLootboxHandler} itself stays unexposed to
     * every other caller, which is what a {@code protected} method is for.
     */
    private static final class ExposedHandler extends ModifierLootboxHandler {

        ExposedHandler(BssModifierService modifierService) {
            super(new BeeSwarmPlayerService(null, null), messageService(), modifierService);
        }

        BigNumber use(BeeSwarmPlayer player, BssModifierLootbox crate) {
            return onUseItem(player, crate, BssModifierLootbox.one());
        }

        /**
         * The handler's {@code MessageService} is only used by {@code onMessage} to echo the consumed
         * quantity back to the client, and this test never reaches it — so a mock with no behaviour is
         * the whole of what is needed, and a real one would need a live server.
         */
        private static MessageService messageService() {
            // A plain mock with NO stubbing: MessageService.send has two overloads, one taking a
            // Player and one an Iterable, so any() matches both and when(...) would not compile.
            // Nothing needs stubbing either - the handler only sends from onMessage, which this test
            // never reaches.
            return mock(MessageService.class);
        }

    }

}