package dev.matswuuu.simulator.beeswarm.item;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssArmorDocument;
import dev.matswuuu.simulator.beeswarm.item.persistent.BssItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerInitializer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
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
 * The four registrations {@code BeeSwarmSimulatorModule.registerBeans()} makes for the armour
 * family, and the save/load round trip that is the only thing any of them can be proven by.
 *
 * <p>{@link BssItemWiringTest} is the template and this is the same shape for the second Wave 2
 * prefix: assert the graph is safe to run, here by removing each registration in turn and
 * asserting the <em>specific</em> failure it causes. A test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("armor")} and asserts it is non-null proves the
 * line is present, and would keep passing the day it stopped meaning anything.
 *
 * <h2>What each registration is worth, and what it costs when it is missing</h2>
 *
 * <ul>
 *   <li><b>{@code GameObject.REGISTRY.registerSubtype("armor", BssArmor.class)}</b> — the section
 *       and the document type string. Missing: {@code SimulatorPlayerInventory.countItem} does
 *       {@code getType(v).equals(itemType)} with a {@code null} type, so the first
 *       {@code addItem} throws {@code NullPointerException: Cannot invoke "String.hashCode()"
 *       because <local2> is null} — with a message that names nothing. Also {@code "Unknown object
 *       type: null"} on a save.</li>
 *   <li><b>{@code GameObjectDocument.REGISTRY.registerSubtype("armor", BssArmorDocument.class)}</b>
 *       — where a piece is written. Missing: {@code "Unknown object type: armor"} on the first
 *       player's save, on a live server, with a green build and a booted plugin. This is the
 *       registration the scoping report called the single most dangerous one and it is the reason
 *       this test exists.</li>
 *   <li><b>{@code gameObjectService.registerConfig} then {@code registerFactory}</b> — where a
 *       piece comes from. Missing config: {@code requireDefinition} throws {@code "No definition
 *       for name: helmet"}. Missing factory: {@code "No game object factory for properties:
 *       ...ArmorDefinition"}. Both are loud, which is why they are the least interesting of the four
 *       and only asserted as a pair.</li>
 * </ul>
 *
 * <p>There is a <b>fifth</b> registration, in a different file and a different registry:
 * {@code new NamedType(BssArmorDocument.class, BssArmor.TYPE)} on the plugin's
 * {@code ObjectMapper}. {@code GameObjectDocument.REGISTRY} covers the write direction and
 * Jackson's own {@code @JsonTypeInfo} covers the read direction, and neither implies the other — so
 * a missing NamedType throws {@code InvalidTypeIdException} when a stored player is read back.
 * {@link #aStoredArmourPieceReadsBackThroughJackson()} covers it.
 *
 * <p><b>The order of the armour's four, and their presence in the composition root, is asserted
 * from source</b> — {@link #theCompositionRootRegistersTheArmourInThatOrder()}, the armour
 * counterpart of {@code BssItemWiringTest}'s. {@code registerBeans()} needs a live {@code Plugin}
 * and a completed {@code preInit()}, so no unit test can run it, and both {@code REGISTRY}s are
 * process-wide statics this class's own {@code @BeforeAll} has to populate for the rest of the
 * suite.
 *
 * <p><b>What is different from the tool, and is the point of this slice:</b> armour has its own
 * document class rather than a subtype of {@code BssItemDocument}, and it stores a second field.
 * {@link #anArmourDocumentCarriesTheSlotAndTheToolDocumentDoesNot()} is why, and
 * {@link #aPlayerWithAToolAndFourPiecesOfArmourRoundTripsThroughItsOwnDocument()} is what that
 * costs at the only place it shows up — a real player's save, with five slots filled at once.
 */
class BssArmorWiringTest {

    private static final UUID PLAYER_ID = new UUID(9, 14);

    /**
     * Both families' four registrations, forced. Both {@code @BeforeAll}s in this package run in
     * the same JVM against the same two static registries, so a class that registered only its own
     * would leave the other family's tests reading {@code null} — which is exactly the failure this
     * suite is about, so it is set up once, here, for both.
     */
    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);
        GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmorDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssArmorWiringTest"));
        when(server.getName()).thenReturn("BssArmorWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    /** The armour half of the four registrations, in the order {@code registerBeans()} makes them. */
    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.armorConfig());
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));
        return service;
    }

    // --- the two registries ---

    @Test
    void theArmourIsRegisteredInBothRegistries() {
        assertSame(BssArmor.class, GameObject.REGISTRY.getSubclass(BssArmor.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read");
        assertSame(BssArmorDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssArmor.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with - and it is a different map from the one above, so the tool's "
                        + "two registrations say nothing about the armour's");
        assertEquals(BssArmor.TYPE, GameObject.REGISTRY.getSubtype(BssArmor.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void armourHasItsOwnDocumentClassRatherThanASubtypeOfTheTools() {
        // The one structural difference from the tool, stated as a test. GameObjectDocument<T> is
        // typed, and a hat is not a BssTool; a second subtype of BssItemDocument would have put a
        // cast on every read. Two sibling classes is the platform's own shape too - AuraDocument,
        // PetDocument and StatBoosterItemDocument are three classes, not one with three subtypes.
        assertFalse(BssItemDocument.class.isAssignableFrom(BssArmorDocument.class),
                "BssArmorDocument is a sibling of BssItemDocument, not a subclass");
        assertFalse(BssArmorDocument.class.isAssignableFrom(BssItemDocument.class));
        assertEquals(GameObjectDocument.class, BssArmorDocument.class.getSuperclass(),
                "and it extends the platform's document directly, as BssItemDocument does");
    }

    @Test
    void gameObjectDocumentFromResolvesTheRegisteredDocumentClass() {
        // The two-registry lookup, exercised in the one direction that touches both: from() reads
        // GameObject.REGISTRY to learn the type string, then GameObjectDocument.REGISTRY to learn
        // the document class. Both entries are what this class's @BeforeAll installs, so this
        // cannot see a missing LINE in registerBeans() - that is what the source assertion is for,
        // and the reason it exists. What it does pin is the mechanism: the type string that
        // decides the lookup, and the class the lookup has to land on.
        BssArmor helmet = wiredService().create("helmet");

        // Assigned as BssArmorDocument, not as GameObjectDocument<BssArmor>: from() is
        // <T extends GameObject, D extends GameObjectDocument<T>>, so naming the concrete class
        // here is what makes the assertion about WHICH document class the lookup lands on
        // compile-time visible. A hat cannot be written through a tool's document - GameObjectDocument
        // is generic in the item type - and this is where that stops it.
        BssArmorDocument document = GameObjectDocument.from(helmet);

        assertNotNull(document,
                "and it resolves, because both registries hold the entry this class installed");
        assertEquals("helmet", document.getName());
        assertEquals(EquipmentSlot.HAT, document.getSlot(),
                "with the slot on it, which is the field the tool's document does not have");
    }

    @Test
    void anUnregisteredGameObjectSubtypeResolvesToNullRatherThanThrowing() {
        // What a missing GameObject.REGISTRY line looks like from the other side: getSubtype
        // answers null for a class it does not hold, it does not throw. That null is the
        // NullPointerException in countItem and the "Unknown object type: null" on a save - so a
        // missing registerSubtype is invisible until a player's inventory is written.
        assertNull(GameObject.REGISTRY.getSubtype(BssEquipment.class),
                "an unregistered GameObject subtype resolves to null, not to an error");
        assertNull(GameObjectDocument.REGISTRY.getSubclass("not-a-registered-type"),
                "and a document type nothing registered resolves to null, which "
                        + "GameObjectDocument.from turns into IllegalStateException"
                        + "(\"Unknown object type: null\")");
    }

    // --- the round trip, which is the only proof that any of it works ---

    @Test
    @SuppressWarnings("unchecked")
    void aPieceOfArmourSurvivesTheInventoryDocumentRoundTrip() {
        BssArmor armor = wiredService().create("helmet");

        PlayerInventoryDocument document = PlayerInventoryDocument.from(inventoryWith(armor));
        String json = mapper().writeValueAsString(document);
        PlayerInventoryDocument reread = mapper().readValue(json, PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssArmorDocument.class, stored.get(0));

        BssArmor restored = GameObjectDocument.to(
                (GameObjectDocument<BssArmor>) (GameObjectDocument<?>) stored.get(0));
        assertEquals("helmet", restored.getName());
        assertEquals(EquipmentSlot.HAT, restored.getSlot(),
                "and its slot, which is the one field the tool's document does not carry");
        // Nothing else: a BssArmorDocument stores the name and the slot, and the buffs come back
        // from the config through SimulatorPlayerInitializer.initializeData's normalize sweep. That
        // is the platform's contract for every config-driven object (OrePickaxeDocument stores one
        // field too), and it is why this test asserts the name and the slot rather than a stat.
        assertTrue(restored.getStats().isEmpty(),
                "a document carries no buffs - they are re-applied by normalize, and a document "
                        + "that persisted them would give the save file a second copy of the "
                        + "balance numbers");
    }

    @Test
    void anArmourDocumentCarriesTheSlotAndTheToolDocumentDoesNot() {
        // Why the document is a second class and has a second field, asserted rather than argued.
        //
        // A tool's slot is a final constant, so a restored BssTool is never missing one and there
        // is nothing to store. An armour's slot is a definition field, so a restored BssArmor
        // would be null until something normalised it - and getSlot() on it would throw, from a
        // stat read or an equip, rather than degrade to "grants nothing" the way a removed config
        // entry does. One enum constant, which cannot drift the way a balance number can, is
        // cheaper than a nullable field.
        //
        // It is also not redundant with the equipment map: the map says where a piece is WORN, and
        // this says what the piece IS. A hat in the inventory and unequipped has a slot and no map
        // entry.
        BeeSwarmPlayer player = playerHolding("helmet", "scooper");
        new BssEquipment(wiredService()).equip(player, "helmet");
        new BssEquipment(toolService()).equip(player, "scooper");

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        BeeSwarmPlayer restored = document.read();

        assertEquals(EquipmentSlot.HAT, restored.getInventory().getEquipped(EquipmentSlot.HAT)
                        .orElseThrow().getSlot(),
                "an equipped piece is whole the moment the document is read - getSlot() cannot "
                        + "throw from a stat read");
        assertEquals(EquipmentSlot.TOOL, restored.getInventory().getEquipped(EquipmentSlot.TOOL)
                        .orElseThrow().getSlot(),
                "and a tool's is a constant that no document needed to store");
    }

    @Test
    void aStoredArmourPieceReadsBackThroughJackson() {
        BssArmor armor = wiredService().create("diamond-mask");

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(armor)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored piece has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() registers. "
                        + "GameObjectDocument.REGISTRY does not reach it - without the NamedType "
                        + "this throws InvalidTypeIdException: Could not resolve type id 'armor' as "
                        + "a subtype of GameObjectDocument.");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals("diamond-mask", restored.getName());
    }

    @Test
    void aToolAndAPieceOfArmourCoexistInOneStoredInventory() {
        // The two registrations really are independent, and one document class really is not
        // enough: both items in one multimap, one round trip, and each comes back as its own type
        // through its own type id. A single BssItemDocument would have had to pick one.
        BssTool tool = toolService().create("scooper");
        BssArmor armor = wiredService().create("helmet");

        PlayerInventoryDocument document = PlayerInventoryDocument.from(inventoryWith(tool, armor));
        PlayerInventoryDocument reread = mapper().readValue(
                mapper().writeValueAsString(document), PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(2, stored.size());
        assertEquals(List.of(BssItemDocument.class, BssArmorDocument.class),
                stored.stream().map(Object::getClass).toList());
    }

    @Test
    void aPlayerWithAToolAndFourPiecesOfArmourRoundTripsThroughItsOwnDocument() {
        // The whole shape, not just the inventory: BeeSwarmPlayerDocument.write then .read, with
        // every one of the five slots the item family occupies filled at once. read() is the call
        // PlayerInventoryDocument.to makes, so this is what Mongo does on every load - and it is
        // the case the tool-only version of this test could not reach, because EquipmentSlot had
        // one constant and one type string could not be confused with another.
        BeeSwarmPlayer player = playerHolding("scooper");
        for (String piece : List.of("helmet", "backpack", "quantum-belt", "quantum-boots")) {
            player.getInventory().setDefaultItemLimit(8);
            assertTrue(new BeeSwarmPlayerService(null, null)
                    .addItem(player, wiredService().create(piece)), "fixture could not place " + piece);
        }
        BssEquipment equipment = new BssEquipment(wiredService());
        equipment.equip(player, "scooper");
        equipment.equip(player, "helmet");
        equipment.equip(player, "backpack");
        equipment.equip(player, "quantum-belt");
        equipment.equip(player, "quantum-boots");

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        BeeSwarmPlayer restored = document.read();

        assertEquals(Map.of(
                        EquipmentSlot.TOOL, "scooper",
                        EquipmentSlot.HAT, "helmet",
                        EquipmentSlot.BAG, "backpack",
                        EquipmentSlot.BELT, "quantum-belt",
                        EquipmentSlot.BOOTS, "quantum-boots"),
                restored.getInventory().getEquipment(),
                "all five slots survive, because the map is keyed by the enum and the enum has five "
                        + "constants - and each name resolves back to the piece the inventory "
                        + "document restored");
        for (EquipmentSlot slot : restored.getInventory().getEquipment().keySet()) {
            assertTrue(restored.getInventory().getEquipped(slot).isPresent(),
                    slot + " names something the player no longer has");
        }
    }

    // --- the config and the factory, which fail loudly ---

    @Test
    void aRegisteredConfigAndFactoryProduceEveryArmourPiece() {
        GameObjectService service = wiredService();

        assertEquals(34, service.getAllDefinitions(ArmorDefinition.class).size());
        assertEquals(34, service.getAllDefinitions(ArmorDefinition.class).stream()
                .map(ArmorDefinition::getName)
                .distinct()
                .count(), "and 34 distinct names - GameObjectService keys them globally, so a "
                        + "duplicate would shadow another game's item, and a hat duplicating a "
                        + "tool's name would make the equipment map's name lookup ambiguous");
        assertNotNull(service.create("helmet"));
    }

    @Test
    void theToolsAndTheArmourShareOneGlobalNameSpace() {
        // Why there are two config beans and two registerConfig calls rather than one: they land
        // in the same allDefinitions map, so this is the check that a future item family cannot
        // reuse a name from either.
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerConfig(BssTestConfigs.armorConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));

        assertEquals(20, service.getAllDefinitions(ToolDefinition.class).size());
        assertEquals(34, service.getAllDefinitions(ArmorDefinition.class).size());
        assertNotNull(service.create("scooper"));
        assertNotNull(service.create("helmet"));
    }
    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.armorConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create("helmet"));
        assertTrue(thrown.getMessage().contains("ArmorDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new ArmorItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("helmet"));
        assertTrue(thrown.getMessage().contains("helmet"), thrown.getMessage());
    }

    // --- what the composition root is required to look like after this slice ---

    @Test
    void theCompositionRootRegistersTheArmourInThatOrder() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmor.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssArmor.TYPE, BssArmorDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getArmorConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ArmorItemFactory(statService));");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the armour in "
                        + "GameObject.REGISTRY. Without it SimulatorPlayerInventory.countItem "
                        + "compares a null type and the first addItem throws an NPE that names "
                        + "nothing:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);

        // And the tool's four are still there, still in order, and still BEFORE the armour's -
        // grouping the two families rather than interleaving them is what makes "the armour is
        // registered the same four ways, next to the tool's" checkable with one's eyes.
        int toolObject = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);");
        int toolDocument = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);");
        int toolConfig = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getItemConfig());");
        int toolFactory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ToolItemFactory(statService));");
        assertTrue(toolObject >= 0 && toolDocument > toolObject && toolConfig > toolDocument
                        && toolFactory > toolConfig,
                "the tool's four registrations must still be present and in order:\n" + registerBeans);
        assertTrue(objectSubtype > toolFactory,
                "and the armour's four must follow the tool's four, not interleave with them:\n"
                        + registerBeans);
    }

    @Test
    void thePluginRegistersTheArmourDocumentsJsonSubtype() {
        // The fifth registration, and the one that lives in a different file and a different
        // registry. GameObjectDocument.REGISTRY is the write direction; Jackson's @JsonTypeInfo is
        // the read direction; neither reaches the other, and without this NamedType a stored mask
        // throws InvalidTypeIdException on the next login rather than at boot.
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssArmorDocument.class, BssArmor.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the armour document's NamedType on "
                        + "the platform's ObjectMapper, or a stored piece cannot be read back:\n" + init);
    }

    @Test
    void theConfigModuleRegistersTheArmourPrefix() {
        // A prefix nobody registered is a file nobody reads: armor.yml would sit in the merged
        // tree, bind into nothing, and the whole family would be unreachable with a green build.
        String module = BssItemWiringTest.readSource("BeeSwarmConfigModule.java");

        assertTrue(module.contains("registerConfig(BssArmorConfig.class, "
                        + "\"simulator.beeswarm.item.shopItem.armor\")"),
                "BeeSwarmConfigModule.registerConfigs() must bind BssArmorConfig at the prefix "
                        + "configs/armor.yml uses, or the file is never read:\n" + module);
    }

    // --- helpers ---

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
    }

    /** The tool's two config/factory registrations, for the tests that need both families. */
    private static GameObjectService toolService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        return service;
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

    /**
     * A player with real stats and room for both families, holding whatever {@code itemName} names
     * in whichever catalogue declares it. Placed through {@link BeeSwarmPlayerService#addItem}
     * because {@code SimulatorPlayerInventory.addItem} is package-private in
     * {@code dev.matswuuu.simulator.player} and this package is not that one.
     */
    private static BeeSwarmPlayer playerHolding(String... itemNames) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(8);
        player.getInventory().setLimits(new HashMap<>(Map.of(BssTool.TYPE, 8, BssArmor.TYPE, 8)));
        BeeSwarmPlayerService service = new BeeSwarmPlayerService(null, null);
        for (String itemName : itemNames) {
            GameObject item = itemName.contains("-mask") || itemName.equals("helmet")
                    || itemName.equals("diamond-mask")
                    ? wiredService().create(itemName)
                    : toolService().create(itemName);
            assertTrue(service.addItem(player, item), "the fixture could not place " + itemName);
        }
        return player;
    }

}
