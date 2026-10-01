package dev.matswuuu.simulator.beeswarm.item;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.GameServices;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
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
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * The three registrations {@code BeeSwarmSimulatorModule.registerBeans()} makes for the item
 * slice, and the save/load round trip that is the only thing any of them can be proven by.
 *
 * <p>The pattern is {@code BeeSwarmWiringTest}'s: assert the graph is safe to run, here by
 * removing each registration in turn and asserting the <em>specific</em> failure it causes. That is
 * the only form of these assertions that is not vacuous — a test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("tool")} and asserts it is non-null proves the
 * line is present, and would keep passing the day it stopped meaning anything.
 *
 * <h2>What each registration is worth, and what it costs when it is missing</h2>
 *
 * <ul>
 *   <li><b>{@code GameObject.REGISTRY.registerSubtype("tool", BssTool.class)}</b> — the section and
 *       the document type string. Missing: {@code SimulatorPlayerInventory.countItem} does
 *       {@code getType(v).equals(itemType)} with a {@code null} type, so the first
 *       {@code addItem} throws {@code NullPointerException: Cannot invoke "String.hashCode()"
 *       because <local2> is null}. Also {@code "Unknown object type: null"} on a save.</li>
 *   <li><b>{@code GameObjectDocument.REGISTRY.registerSubtype("tool", BssItemDocument.class)}</b> —
 *       where a tool is written. Missing: {@code "Unknown object type: tool"} on the first
 *       player's save, on a live server, with a green build and a booted plugin. This is the
 *       registration the scoping report called the single most dangerous one and it is the reason
 *       this test exists.</li>
 *   <li><b>{@code gameObjectService.registerConfig} then {@code registerFactory}</b> — where a
 *       tool comes from. Missing config: {@code requireDefinition} throws
 *       {@code "No definition for name: scooper"}. Missing factory:
 *       {@code "No game object factory for properties: ...ToolDefinition"}. Both are loud, which
 *       is why they are the least interesting of the three and only asserted as a pair.</li>
 * </ul>
 *
 * <p>There is a <b>fourth</b> registration, in a different file and a different registry:
 * {@code new NamedType(BssItemDocument.class, BssTool.TYPE)} on the plugin's {@code ObjectMapper}.
 * {@code GameObjectDocument.REGISTRY} covers the write direction and Jackson's own
 * {@code @JsonTypeInfo} covers the read direction, and neither implies the other — so a missing
 * NamedType throws {@code InvalidTypeIdException} when a stored player is read back, which is the
 * same class of failure as a missing document registration and about as likely to be found before
 * it hurts somebody. {@link #aStoredToolReadsBackThroughJackson()} covers it.
 *
 * <p><b>The order of the four, and their presence in the composition root, is asserted from
 * source</b> — {@link #theCompositionRootRegistersTheItemInThatOrder()}. That is the only mechanism
 * that can see them: {@code registerBeans()} needs a live {@code Plugin} and a completed
 * {@code preInit()}, so no unit test can run it, and {@code GameObject.REGISTRY} /
 * {@code GameObjectDocument.REGISTRY} are process-wide statics that this class's own
 * {@code @BeforeAll} has to populate for the rest of the suite. Reading the file is uglier than
 * reading a registry, and it is the difference between a test that would notice the line being
 * deleted and one that would not. It <b>fails</b> if the file is not where it expects rather than
 * skipping, because a skip here is exactly the vacuity this class exists to avoid.
 *
 * <p><b>Public for one reason</b>: {@code registerBeansBody()} and {@link #readSource} are how a
 * test in another package asserts something about the composition root, and
 * {@code CollectionProgressBridgeTest.theCompositionRootBuildsOneBridgeAndGivesItToBothPaySites}
 * needs them for exactly that. A copy of the path list in the second class would be a second thing
 * to keep in step with this one's, and it is the file's location that has to stay right - which is
 * the whole reason this class fails rather than skips.
 */
public class BssItemWiringTest {

    private static final UUID PLAYER_ID = new UUID(9, 13);

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssItemWiringTest"));
        when(server.getName()).thenReturn("BssItemWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    /** The three registrations, in the order {@code registerBeans()} makes them. */
    static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));
        return service;
    }

    // --- the two registries ---

    @Test
    void theToolIsRegisteredInBothRegistries() {
        assertSame(BssTool.class, GameObject.REGISTRY.getSubclass(BssTool.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read");
        assertSame(BssItemDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssTool.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with - and it is a different map from the one above");
        assertEquals(BssTool.TYPE, GameObject.REGISTRY.getSubtype(BssTool.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void anUnregisteredGameObjectSubtypeResolvesToNullRatherThanThrowing() {
        // What the missing GameObject.REGISTRY line looks like from the other side: getSubtype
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
    void aToolSurvivesTheInventoryDocumentRoundTrip() {
        BssTool tool = wiredService().create("scooper");

        PlayerInventoryDocument document =
                PlayerInventoryDocument.from(inventoryWith(tool));
        String json = mapper().writeValueAsString(document);
        PlayerInventoryDocument reread = mapper().readValue(json, PlayerInventoryDocument.class);

        List<GameObjectDocument<?>> stored = reread.getItems().get(SimulatorPlayerInventory.OTHER);
        assertEquals(1, stored.size());
        assertInstanceOf(BssItemDocument.class, stored.get(0));

        BssTool restored = GameObjectDocument.to(
                (GameObjectDocument<BssTool>) (GameObjectDocument<?>) stored.get(0));
        assertEquals("scooper", restored.getName());
        assertEquals(EquipmentSlot.TOOL, restored.getSlot());
        // Nothing else: a BssItemDocument stores the name and nothing more, and the buffs come back
        // from the config through SimulatorPlayerInitializer.initializeData's normalize sweep.
        // That is the platform's contract for every config-driven object (OrePickaxeDocument
        // stores one field too) and it is why this test asserts the name rather than a stat.
        assertTrue(restored.getStats().isEmpty(),
                "a document carries the name only - the buffs are re-applied by normalize, and a "
                        + "document that persisted them would give the save file a second copy of "
                        + "the balance numbers");
    }

    @Test
    void aStoredToolReadsBackThroughJackson() {
        BssTool tool = wiredService().create("scooper");

        String json = mapper().writeValueAsString(PlayerInventoryDocument.from(inventoryWith(tool)));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> mapper().readValue(json, PlayerInventoryDocument.class),
                "a stored tool has to resolve its own type id, and the only thing that teaches "
                        + "Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() "
                        + "registers. GameObjectDocument.REGISTRY does not reach it - without the "
                        + "NamedType this throws InvalidTypeIdException: Could not resolve type id "
                        + "'tool' as a subtype of GameObjectDocument.");

        GameObject restored = GameObjectDocument.to(reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals("scooper", restored.getName());
    }

    @Test
    void aPlayerWithAToolRoundTripsThroughItsOwnDocument() {
        // The whole shape, not just the inventory: BeeSwarmPlayerDocument.write then .read, with a
        // tool in the inventory and equipment pointing at it. read() is the call
        // PlayerInventoryDocument.to makes, so this is what Mongo does on every load.
        BeeSwarmPlayer player = playerHolding("scooper");
        new BssEquipment(wiredService()).equip(player, "scooper");
        player.setPollen(1234.5);
        // Honey since the shop landed, so the round trip carries a balance as a GameResource in the
        // platform's PlayerInventoryDocument rather than as a field of Beeswarm's own. The
        // GameResourceDocument NamedType it needs is the mirror's, added by the shop slice.
        BssTestConfigs.withBalance(player, 99.0);

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        BeeSwarmPlayer restored = document.read();

        assertEquals(1234.5, restored.getPollen(), 1e-9);
        assertEquals(99.0, restored.getHoney(), 1e-9);
        assertEquals("scooper", restored.getInventory().getEquipment().get(EquipmentSlot.TOOL),
                "the equipment map is Beeswarm's own field - PlayerInventoryDocument persists the "
                        + "item multimap and nothing else, so without it every player would log in "
                        + "holding a tool and wearing nothing");
        assertTrue(restored.getInventory().getEquipped(EquipmentSlot.TOOL).isPresent(),
                "and the name resolves back to the tool the inventory document restored");
    }

    @Test
    void theEquipmentMapBindsFromJsonBySlotName() {
        // The shape is the monolith's Map<EquipmentKey, String>, so it serialises as an object
        // keyed by the enum constant's name. Pinned because the alternative - a List of pairs, or
        // an int slot - would silently change every stored player's document.
        String json = mapper().writeValueAsString(Map.of(EquipmentSlot.TOOL, "scooper"));

        Map<EquipmentSlot, String> equipment = assertDoesNotThrow(
                () -> mapper().readValue(json, new TypeReference<Map<EquipmentSlot, String>>() {
                }),
                "EquipmentSlot is an enum, so its constants are the JSON keys");

        assertEquals(Map.of(EquipmentSlot.TOOL, "scooper"), equipment);
    }

    @Test
    void theEquipmentMapIsCopiedInBothDirections() {
        // The document's stated policy, applied to a field that is not just a value. Aliasing here
        // would let a save that is still reading observe an equip that happened in between.
        BeeSwarmPlayer player = playerHolding("scooper");
        player.getInventory().getEquipment().put(EquipmentSlot.TOOL, "scooper");

        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();
        document.getEquipment().put(EquipmentSlot.TOOL, "sabotaged");

        assertEquals("scooper", player.getInventory().getEquipment().get(EquipmentSlot.TOOL),
                "write() hands over a fresh EnumMap, so touching the document cannot reach the "
                        + "live player");
    }

    @Test
    void aReadDocumentDoesNotShareItsMapWithTheNextPlayer() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.getEquipment().put(EquipmentSlot.TOOL, "scooper");

        BeeSwarmPlayer first = document.read();
        first.getInventory().getEquipment().put(EquipmentSlot.TOOL, "pulsar");

        assertEquals("scooper", document.getEquipment().get(EquipmentSlot.TOOL),
                "read() installs a fresh EnumMap too, so one player's equip cannot rewrite the "
                        + "document every later player is loaded from");
    }

    @Test
    void aNullEquipmentBlockIsAnEmptyMapRatherThanAnNpe() {
        // The bees guard, applied to the new field: @Data generates a setter, so a stored
        // {"equipment": null} makes Jackson call it with null, and new EnumMap<>(null) would throw
        // out of the *next equip* rather than at load.
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setId(PLAYER_ID);
        document.setEquipment(null);

        BeeSwarmPlayer player = document.read();

        assertNotNull(player.getInventory().getEquipment());
        assertTrue(player.getInventory().getEquipment().isEmpty());
    }

    @Test
    void aRestoredInventoryIsAFreshMapNotTheStores() {
        BeeSwarmPlayer player = playerHolding("scooper");
        new BssEquipment(wiredService()).equip(player, "scooper");
        BeeSwarmPlayerDocument document = (BeeSwarmPlayerDocument) player.toDocument();

        BeeSwarmPlayer restored = document.read();
        restored.getInventory().getEquipment().put(EquipmentSlot.TOOL, "pulsar");

        assertEquals("scooper", player.getInventory().getEquipment().get(EquipmentSlot.TOOL),
                "PlayerInventoryDocument.to builds a new inventory through createInventory(), and "
                        + "read() then installs the equipment on that one - so two loads of the "
                        + "same document are two independent players");
        assertEquals("scooper", document.getEquipment().get(EquipmentSlot.TOOL),
                "and neither of them is the document's own map");
    }

    // --- the config and the factory, which fail loudly ---

    @Test
    void aRegisteredConfigAndFactoryProduceEveryTool() {
        GameObjectService service = wiredService();

        assertEquals(20, service.getAllDefinitions(ToolDefinition.class).size());
        assertEquals(20, service.getAllDefinitions(ToolDefinition.class).stream()
                .map(ToolDefinition::getName)
                .distinct()
                .count(), "and 20 distinct names - GameObjectService keys them globally, so a "
                        + "duplicate would shadow another game's item");
        assertNotNull(service.create("scooper"));
    }

    @Test
    void aMissingFactoryIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.itemConfig());

        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> service.create("scooper"));
        assertTrue(thrown.getMessage().contains("ToolDefinition"), thrown.getMessage());
    }

    @Test
    void aMissingConfigIsNamed() {
        GameObjectService service = new GameObjectService();
        service.registerFactory(new ToolItemFactory(BssTestConfigs.statService()));

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> service.create("scooper"));
        assertTrue(thrown.getMessage().contains("scooper"), thrown.getMessage());
    }

    // --- what the composition root is required to look like after this slice ---

    @Test
    void gameServicesCarriesThreeComponentsAndOnlyOneIsStillUnread() {
        List<String> components = List.of(GameServices.class.getRecordComponents())
                .stream()
                .map(RecordComponent::getName)
                .toList();

        // The instruction each slice was given: GameServices gains the component its subsystem
        // needs, and BeeSwarmPlayerInitializer gains no parameter. The record is the bundle that
        // makes a later service reachable without the alien-simulator shape of eight services
        // appended to a 27-argument call, so its component list is a contract rather than an
        // implementation detail.
        //
        // It was two components through the ability and shop slices - beeController and equipment -
        // and this assertion said exactly that. Task 24 added `badges`, so the assertion changed.
        // It was NOT weakened: the rule GameServices states is not "two components" but "no
        // component nothing reads", and that is the claim below - one component, `equipment`, is
        // still unread, and it is named as the exception rather than becoming an open-ended list.
        assertEquals(List.of("beeController", "equipment", "badges"), components,
                "three components, in the order the record declares them. If a future wave adds a "
                        + "fourth, this is where it is named - and the comment on `equipment` below "
                        + "is the list of what is still unread");
    }

    @Test
    void theOnlyUnreadGameServicesComponentIsTheEquipment() {
        // GameServices' own rule: a component nothing reads is a lie the compiler cannot catch, so
        // every component must have a reader and the exceptions are named. This decides "has a
        // reader" MECHANICALLY: a component is read if and only if some file outside the record
        // itself calls its accessor, `componentName()`.
        //
        // That is why the previous revision of this class, which asserted a literal set against a
        // literal constant in the same file, was worthless: it could not fail for any edit to the
        // repository. This one fails the day a fourth component arrives unread, and it fails the
        // day `equipment` gets a caller - which is what GameServices' javadoc asks the reader to do.
        //
        // `beeController` and `badges` are read - by BeeSwarmSimulatorModule.postInit and by
        // BeeSwarmPlayerInitializer.initializeData respectively - and that the second of those is a
        // real reader rather than an assumed one is what
        // BssBadgeWiringTest.thePlayerInitializerRegistersTheBadgeProviderOnEveryLoad asserts from
        // the other side.
        Set<String> unread = new LinkedHashSet<>();
        for (RecordComponent component : GameServices.class.getRecordComponents()) {
            if (countAccessorUses(component.getName()) == 0) {
                unread.add(component.getName());
            }
        }

        assertEquals(Set.of("equipment"), unread,
                "the components of GameServices that nothing calls. BssEquipment's one production "
                        + "caller in the monolith was ChangeEquipmentPayloadListener on "
                        + "bss:change-equipment, a client-payload slice, so it is the documented "
                        + "exception. Delete it from this set when a caller appears, and check "
                        + "GameServices' rule still holds");
    }

    /**
     * How many files outside {@code GameServices.java} call {@code componentName()}.
     *
     * <p>A source sweep rather than a reflection sweep because a reader is a <em>call</em>, and the
     * bytecode of a call is a getter invocation on an inlined record instance that reflection cannot
     * distinguish from any other. Reading the text finds exactly the thing being claimed.
     *
     * <p>Deliberately <b>not</b> counting occurrences inside the record's own file: the record
     * declares the accessors, so every component would otherwise read as called and the check would
     * be vacuous in the other direction.
     */
    private static int countAccessorUses(String componentName) {
        String needle = "." + componentName + "()";
        int uses = 0;
        Path root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                if (file.getFileName().toString().equals("GameServices.java")) {
                    continue;
                }
                String text = Files.readString(file);
                int at = text.indexOf(needle);
                while (at >= 0) {
                    uses++;
                    at = text.indexOf(needle, at + needle.length());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for GameServices accessor "
                    + "uses. This test would silently find none and pass.", e);
        }
        return uses;
    }

    @Test
    void thePlayerInitializerStillTakesOneGameSpecificArgument() {
        // The other half of the same instruction. 21 parameters is gameServices plus the
        // platform's 20, and it has not moved since Wave 1 - if a future wave adds a service to
        // GameServices and also a parameter here, this fails.
        assertEquals(21, BeeSwarmPlayerInitializer.class.getConstructors()[0].getParameterCount());
    }

    @Test
    void theCompositionRootRegistersTheItemInThatOrder() {
        String registerBeans = registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssTool.TYPE, BssTool.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssTool.TYPE, BssItemDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getItemConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new ToolItemFactory(statService));");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the tool in "
                        + "GameObject.REGISTRY. Without it SimulatorPlayerInventory.countItem "
                        + "compares a null type and the first addItem throws an NPE that names "
                        + "nothing:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);
    }

    @Test
    void thePluginRegistersTheDocumentsJsonSubtype() {
        // The fourth registration, and the one that lives in a different file and a different
        // registry. GameObjectDocument.REGISTRY is the write direction; Jackson's @JsonTypeInfo
        // is the read direction; neither reaches the other, and without this NamedType a stored
        // tool throws InvalidTypeIdException on the next login rather than at boot.
        String init = readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssItemDocument.class, BssTool.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the item document's NamedType on the "
                        + "platform's ObjectMapper, or a stored tool cannot be read back:\n" + init);
    }

    // --- helpers ---

    /** {@code BeeSwarmSimulatorModule.registerBeans()}, read from the project's own source. */
    public static String registerBeansBody() {
        String source = readSource("BeeSwarmSimulatorModule.java");
        int start = source.indexOf("protected void registerBeans()");
        assertTrue(start >= 0, "registerBeans() is gone from BeeSwarmSimulatorModule:\n" + source);
        return source.substring(start);
    }

    /**
     * A source file from this module, located relative to the test JVM's working directory — which
     * Gradle sets to the {@code :plugin} project directory.
     *
     * <p>Not on the classpath, because the build does not ship sources, and not reflective,
     * because {@code registerBeans()} cannot be invoked without a live server. A file that is not
     * there is a <b>failure</b>: the alternative is a skip, and a skip on the one test that can
     * see the composition root is the same vacuity the rest of this class is written against.
     *
     * <p><b>Searched for by walking the package, not by an enumerated list of roots.</b> It used to
     * enumerate {@code beeswarm/}, {@code beeswarm/config/} and {@code beeswarm/player/}, which meant
     * every new subpackage had to be added here or the assertion that named it threw — and Task 14's
     * jelly wiring test hit exactly that, because {@code item/jelly/} was not on the list. A test
     * that fails for having found a file in a directory nobody remembered is a test about the
     * directory list. The walk finds any file under {@code beeswarm/} by name and still fails loudly
     * when the tree itself cannot be read or the file is genuinely gone.
     */
    public static String readSource(String fileName) {
        for (String root : List.of("src/main/java/dev/matswuuu/simulator/beeswarm/",
                "plugin/src/main/java/dev/matswuuu/simulator/beeswarm/")) {
            Path base = Path.of(root);
            if (!Files.isDirectory(base)) {
                continue;
            }
            try (var files = Files.walk(base)) {
                Path found = files.filter(path -> path.getFileName().toString().equals(fileName))
                        .findFirst().orElse(null);
                if (found != null) {
                    return Files.readString(found);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot search " + base + " for " + fileName, e);
            }
        }
        throw new IllegalStateException("Cannot find " + fileName + " under "
                + Path.of("").toAbsolutePath()
                + " - this test reads the composition root from source because nothing can invoke "
                + "registerBeans() without a live server. If the module was moved, fix the path "
                + "here rather than skipping the assertion.");
    }

    private static ObjectMapper mapper() {
        return ConfigResourcesTest.platformConfigMapper();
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

    private static BeeSwarmPlayer playerHolding(String toolName) {
        BeeSwarmPlayer player = BssTestConfigs.withRealStats(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setDefaultItemLimit(4);
        player.getInventory().setLimits(new HashMap<>(Map.of(BssTool.TYPE, 4)));
        boolean added = new BeeSwarmPlayerService(null, null)
                .addItem(player, wiredService().create(toolName));
        assertTrue(added, "the fixture could not place " + toolName);
        return player;
    }

}
