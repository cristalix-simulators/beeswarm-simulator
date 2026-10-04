package dev.matswuuu.simulator.beeswarm.item;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    // --- what the composition root hands out ---
    //
    // These four are the whole of the "a service is only reachable if something reads it" rule, and
    // they replace the pair that used to sit here. Both were mechanically checked: they reflected
    // over `GameServices.class.getRecordComponents()` and swept the tree for `componentName()`
    // calls. Neither the record nor the accessor shape survives, so the claim is re-expressed against
    // the fields the module now declares - and two claims are added, because the carrier changed and
    // the old tests could not see what the new carrier is for.

    /**
     * The two services the composition root hands out, as declared field names.
     *
     * <p>The instruction each slice was given: the bundle gains the service its subsystem needs, and
     * {@code BeeSwarmPlayerInitializer} gains no parameter. So the inventory is a contract, not an
     * implementation detail - it was two components ({@code beeController}, {@code equipment})
     * through the ability and shop slices, Task 24 added {@code badges}, and the slice that deleted
     * the record did not change what it held.
     *
     * <p><b>Three -> two, and the assertion did not weaken: it moved because the badge system was
     * removed.</b> {@code badgeService} was the third, and the badge service's only reader was
     * {@code BeeSwarmPlayerInitializer}, so nothing about the surviving two changed with it. A third
     * service arriving here has to be named in this test rather than inherited, which is what the
     * "if a future wave needs a fourth" sentence below means.
     *
     * <p><b>Read from the module's source, and that is forced rather than chosen.</b> The record's
     * components were readable by reflection - a record's canonical constructor is reflection-visible
     * - and the obvious translation is {@code BeeSwarmSimulatorModule.class.getDeclaredFields()}.
     * That throws {@code NoClassDefFoundError: ru/cristalix/core/commander/Command} here, because
     * the platform's module hierarchy reaches a {@code ru.cristalix.core} type that only
     * {@code ru.cristalix.core:bukkit-api} supplies and {@code AGENTS.md} forbids on this test
     * classpath. So the file is read, as every other composition-root assertion in this repository
     * reads it, and the filter is by TYPE rather than by name - which is what the next assertion
     * leans on.
     */
    @Test
    void theModuleIsTheBundleAndHoldsTheTwoServicesThatSurvive() {
        assertEquals(List.of("beeController", "equipmentService"), handedOutServices(),
                "the services BeeSwarmSimulatorModule hands out, in declaration order. It replaced "
                        + "the three-component GameServices record, so both survivors are fields of "
                        + "the module rather than record components. The third, `badgeService`, went "
                        + "with the badge system and the named absence test below says which one. "
                        + "If a future wave needs a third, this is where it is named, and the unread "
                        + "set below is the list of what is still unread");
    }

    /**
     * <b>None</b> of the services is read by the player initializer any more, and that is the
     * absence this assertion exists to pin.
     *
     * <p>This was {@code exactlyOneServiceThePlayerInitializerReadsIsTheBadgeService}, and it is
     * replaced rather than deleted because the shape it guarded is still the shape this design
     * rests on: the bundle exists so the player initializer can reach a game service, and a count of
     * one is a fact about a subsystem rather than about the design. What survives the badge removal
     * is the claim that a service reachable through this hook cannot <em>arrive</em> without being
     * named here - which is the alien-simulator shape the bundle exists to avoid, and which a
     * silently added third reader would reproduce.
     *
     * <p><b>The initializer is the scope, and that is the whole point of the bundle.</b> It is the
     * only class in {@code src/main} that holds a reference to the composition root, and it takes it
     * precisely so it can reach the game's services - so "which of the services does the initializer
     * read" has an exact answer, and today that answer is none. The module argument is still passed
     * as that seam; {@code BeeSwarmPlayerInitializer}'s class comment says so, and
     * {@code thePlayerInitializerTakesTheModuleAndOneGameSpecificArgument} pins the signature.
     *
     * <p>Not the same thing as the unread set below, and deliberately not folded into it:
     * {@code beeController} is read by nobody <em>here</em> but is very much read - by
     * {@code postInit()}, which starts its scheduled task, and by the four constructor arguments
     * {@code registerBeans()} passes it.
     */
    @Test
    void noServiceThePlayerInitializerReadsAnyLonger() {
        Set<String> readByTheInitializer = new LinkedHashSet<>();
        for (String service : handedOutServices()) {
            if (initializerReadsOf(service) > 0) {
                readByTheInitializer.add(service);
            }
        }

        assertEquals(Set.of(), readByTheInitializer,
                "BeeSwarmPlayerInitializer reaches a module service again. It read exactly one for "
                        + "the badge system's whole life and reads none since; a service reachable "
                        + "through this hook has to be named in this test rather than appear by "
                        + "accident, and the name it is reached by is not one of the handed-out "
                        + "fields. A reader here is the alien-simulator shape the bundle exists to "
                        + "avoid - a service copied out of the module instead of read off it");
    }

    /**
     * The only field the module declares that nothing reads is the equipment service.
     *
     * <p>The composition root's rule: a service nothing reads is a lie the compiler cannot catch, so
     * every field it declares must have a reader and the exceptions are named. This decides "has a
     * reader" MECHANICALLY - {@link #productionReadsOf(String)} - and it decides it over
     * <em>every declared field</em>, not only the three the deleted record held.
     *
     * <p><b>That widening is the strengthening, and it was a mutation that found it.</b> The first
     * version of this test iterated the record's old three component names, so a fourth field of a
     * type nothing here had heard of - {@code private BssFieldEffectService fieldEffectService;} -
     * left the unread set untouched and the assertion passed. Filtering the inventory by TYPE is
     * what makes the first assertion useful for the three; it is what made it useless for anything
     * else, and enumerating the file's own declarations is what covers both. The list is therefore
     * read from {@link #declaredFields()}, not from {@link #handedOutServices()}.
     *
     * <p>The other half of the same instruction, that a literal set compared against a literal
     * constant in the same file could not fail for any edit, is why every name here comes out of the
     * module's own text.
     *
     * <p>The read fields are read for different reasons and none of them is interesting on its own:
     * {@code beeController} by {@code postInit()} and the four handler constructions in
     * {@code registerBeans()}, {@code beeswarmPlayerService} by the shop and donate registrations,
     * the eight sweeps and the placer by the hooks they are scheduled from. The claim is only that
     * every one of them has at least one. {@code badgeService} used to be the second line of that
     * list - read by {@code BeeSwarmPlayerInitializer.initializeData} - and its field left with the
     * badge system, so the set this test compares against is the one it was before that slice and
     * not the one it was after.
     */
    @Test
    void theOnlyServiceTheModuleHoldsWithNoReaderIsTheEquipment() {
        Set<String> unread = new LinkedHashSet<>();
        for (String service : declaredFields()) {
            if (productionReadsOf(service) == 0) {
                unread.add(service);
            }
        }

        assertEquals(Set.of("equipmentService"), unread,
                "the fields of the module that nothing reads. BssEquipment's one production "
                        + "caller in the monolith was ChangeEquipmentPayloadListener on "
                        + "bss:change-equipment, a client-payload slice, so it is the documented "
                        + "exception. Delete it from this set when a caller appears, and check the "
                        + "composition root's rule still holds");
    }

    /**
     * No field of the module is named for a bunny, an easter or a celebration.
     *
     * <p><b>The successor to the deleted {@code BssCelebrationWiringTest}'s
     * {@code theManagerIsNotAFieldOfTheCompositionRootBecauseItsOnlyReadersAreTheTwoSeams}, and it
     * is a stronger claim than the one it replaces.</b> That test asserted a count of zero over
     * three name fragments with one documented exception carved out — {@code celebrationService} was
     * a field precisely because {@code postInit()}'s {@code scheduleRepeating} needed it. With the
     * system gone there is no exception to carve out, so the claim becomes unconditional: the
     * composition root holds nothing named for any of it, ever, and a field arriving under one of
     * these names has to be justified in this file rather than assumed.
     *
     * <p>Three fragments rather than one, and the reason is that they are not synonyms. A field
     * named {@code celebrationService} names a <em>service</em>; one named {@code easterBunnies}
     * names the <em>manager</em>, and {@code bunnyPort} names its port. The deleted subsystem had
     * all three shapes at once — the service was a field and the other two were deliberately bare
     * {@code new}s — so a sweep for the word "celebration" alone would have watched only one of the
     * three failure modes.
     *
     * <p>Case-insensitive and over {@link #declaredFields()}, which is a source sweep, so a Lombok
     * field would not appear — and none of these three could be Lombok's, since all three were
     * hand-written declarations. The claim is about the module's <em>fields</em> and nothing else;
     * comments naming the removal are the subject of
     * {@code BssFlameWiringTest.noCelebrationCodeSurvivesInTheCompositionRoot}'s narrower code-only
     * sweep, and {@code BssFlameWiringTest.theCelebrationPackageIsGone} is what would catch the
     * package itself.
     */
    @Test
    void noFieldOfTheModuleIsNamedForABunnyOrACelebration() {
        List<String> offenders = declaredFields().stream()
                .filter(name -> {
                    String lower = name.toLowerCase(java.util.Locale.ROOT);
                    return lower.contains("easter") || lower.contains("bunny")
                            || lower.contains("celebration");
                })
                .toList();

        assertEquals(List.of(), offenders,
                "the composition root declares a field named for a bunny or a celebration again. The "
                        + "celebration system was removed - package, config prefix, "
                        + "configs/celebration.yml, the sweep, both Wada seam suppliers and the two "
                        + "public constants - so a field here names a class which no longer exists, "
                        + "or reintroduces the family through a back door. Note that this watches "
                        + "the module's fields only: a comment may and does name the removal.\n"
                        + declaredFields());
    }

    /**
     * The initializer takes the module, and still takes exactly one game-specific argument.
     *
     * <p>The other half of the same instruction. The parameters are the module plus the platform's
     * own list, and it had not moved since Wave 1 - if a future platform release adds one here, this
     * fails, which is what it is for. The type is asserted too, because the arity alone would still
     * pass if the game-specific argument had quietly become a second copy of one of the services,
     * which is the shape the bundle was supposed to end.
     *
     * <p><b>21 -> 22, and the assertion did not weaken: it moved because the platform did.</b>
     * {@code dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT} resolved to {@code 3483859a} at
     * 17:36 on 2026-10-03, mid-slice, and that build added {@code QuestService} to
     * {@code SimulatorPlayerInitializer}'s constructor between {@code BattlePassService} and
     * {@code BoosterService}. This repository could not compile against it until
     * {@code BeeSwarmPlayerInitializer} passed the new argument through, so the count followed.
     * The number is a fact about the platform and not a choice: holding it at 21 would assert a
     * constructor this codebase can no longer call.
     */
    @Test
    void thePlayerInitializerTakesTheModuleAndOneGameSpecificArgument() {
        Class<?>[] parameters = BeeSwarmPlayerInitializer.class.getConstructors()[0].getParameterTypes();
        assertEquals(22, parameters.length,
                "the module plus the platform's 21. This was 21 until the platform's 3483859a added "
                        + "QuestService to the base initializer's constructor; the assertion's "
                        + "meaning - the game-specific argument is the ONLY one of its kind here - is "
                        + "asserted by the name check below and is unaffected");
        // By NAME, not by Class identity: BeeSwarmSimulatorModule cannot be class-loaded on this
        // module's test classpath at all - Class.forName on it throws
        // NoClassDefFoundError: ru/cristalix/core/commander/Command, because the platform's module
        // hierarchy reaches a ru.cristalix.core type that ru.cristalix.core:bukkit-api would supply
        // and AGENTS.md forbids here. That is why every composition-root assertion in this
        // repository reads the file's source rather than its reflection.
        assertEquals("dev.matswuuu.simulator.beeswarm.BeeSwarmSimulatorModule",
                parameters[0].getName(),
                "and the game-specific argument is still FIRST and is still the whole bundle rather "
                        + "than a single service copied out of it. A copy would be a second "
                        + "construction-time snapshot of something the module owns, and the reader "
                        + "would stop being a reader");
    }

    /**
     * The record is gone, and nothing in code names it any more.
     *
     * <p>Both halves, because either alone is half a test. A file that still existed would be a dead
     * class with a javadoc stating the rule the module now states; a comment may still say the word,
     * because prose explaining a removal is exactly what should survive it.
     *
     * <p>Comments and string literals are stripped before the sweep, which is what makes this
     * stronger than a {@code contains}: twenty-odd files here used to mention the record by name to
     * argue from its rule, and those mentions are legitimate - only a reference the compiler could
     * resolve is a failure.
     */
    @Test
    void thereIsNoGameServicesRecordLeftAndNoCodeNamesIt() {
        Path root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        Path deleted = root.resolve("GameServices.java");
        assertFalse(Files.exists(deleted),
                "GameServices.java is back. The composition root holds its three services as fields "
                        + "and states the rule itself; a second carrier for the same three would be "
                        + "the lie the rule exists to prevent: " + deleted);

        List<String> offenders = new ArrayList<>();
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = stripCommentsAndStrings(Files.readString(file));
                if (code.contains("GameServices")) {
                    offenders.add(root.relativize(file).toString());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for a surviving reference to "
                    + "the deleted record. This test would silently find none and pass.", e);
        }
        assertEquals(List.of(), offenders,
                "files whose CODE still names GameServices. A javadoc mention is fine and expected; "
                        + "an import, a type, a field or a call is not, because the class is gone");
    }

    /**
     * The badge package is gone, and nothing in code names it any more.
     *
     * <p><b>Both halves, and the directory listing is the half a count cannot do.</b>
     * {@link #theModuleIsTheBundleAndHoldsTheTwoServicesThatSurvive()} pins the composition root,
     * which is one place; this pins the package, which is seven classes and a config prefix. A file
     * that still existed would be a dead class with a javadoc describing a system nobody can reach,
     * and it would be reachable from a {@code static} import.
     *
     * <p>Comments and string literals are stripped before the sweep, for
     * {@link #thereIsNoGameServicesRecordLeftAndNoCodeNamesIt()}'s reason: the word "badge" appears
     * in surviving prose legitimately - {@code shop.yml} even ships a {@code badge-shop} - and only a
     * reference the compiler could resolve is a failure. The needle is the package's own simple
     * prefix {@code BssBadge}, not the bare word, so a surviving mention of a badge in a comment
     * cannot fail this and a stray {@code import ...badge.BssBadgeService;} certainly can.
     *
     * <p><b>This is the guard that replaced twenty-five deleted tests.</b> Every one of them read
     * the catalogue, drove a promotion or measured a stat bonus, so there was nothing left to assert
     * except that the subsystem is not there any more - and this says exactly that, over the whole
     * tree rather than at one call site.
     */
    @Test
    void theBadgePackageIsGoneAndNoCodeInTheTreeNamesABadge() {
        Path root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        Path deleted = root.resolve("badge");
        assertFalse(Files.exists(deleted),
                "The badge package is back. The system was removed - seven classes, a config prefix, "
                        + "the persisted per-player badge map and the StatProvider that granted its "
                        + "bonuses - so a directory here is either a dead subsystem or a second, "
                        + "differently-shaped one: " + deleted);

        List<String> offenders = new ArrayList<>();
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = stripCommentsAndStrings(Files.readString(file));
                if (code.contains("BssBadge") || code.contains("beeswarm.badge")) {
                    offenders.add(root.relativize(file).toString());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for a surviving reference to "
                    + "the deleted badge package. This test would silently find none and pass.", e);
        }
        assertEquals(List.of(), offenders,
                "files whose CODE still names a badge class or the badge package. A javadoc mention "
                        + "is fine and expected - the removal's own comments are - but an import, a "
                        + "type, a field or a call is not, because the seven classes are gone");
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

    /**
     * The names of the game services the composition root declares fields of, in declaration order.
     *
     * <p>Scoped to the three it actually hands out rather than to every field it declares, because
     * the module also holds eight services whose reader is its own {@code postInit()} -
     * {@code effectService}, {@code sprinklerService} and the rest - and those are ordinary private
     * state, not part of any bundle.
     *
     * <p>From source, not reflection: see
     * {@link #theModuleIsTheBundleAndHoldsExactlyTheThreeServicesTheRecordHeld()} for why
     * {@code getDeclaredFields()} is not available on the module class here. The match is on the
     * declared TYPE, so a service renamed to something unrecognisable is still found and the
     * inventory assertion names it.
     */
    public static List<String> handedOutServices() {
        List<String> names = new ArrayList<>();
        for (String line : readSource(MODULE_FILE).split("\n")) {
            String trimmed = line.strip();
            for (String type : HANDED_OUT_TYPES) {
                Matcher field = DECLARED_FIELD.matcher(trimmed);
                if (field.matches() && simpleName(field.group(1)).equals(type)) {
                    names.add(field.group(2));
                }
            }
        }
        return names;
    }

    /** The composition root's own file name, which several source sweeps read by name. */
    public static final String MODULE_FILE = "BeeSwarmSimulatorModule.java";

    /**
     * The player initializer - the one class the bundle exists for, and the one class in
     * {@code src/main} that holds a reference to the module at all.
     */
    public static final String INITIALIZER_FILE = "BeeSwarmPlayerInitializer.java";

    /**
     * A declared field: modifiers, then a simple type name, then the field's own name.
     *
     * <p>Two groups rather than one regex per type, so a field is matched once and its type and name
     * compared in Java - which keeps the pattern readable and lets the inventory assertion report a
     * name that is <em>wrong</em> rather than a name that is missing.
     */
    // The type group accepts dots so that a field declared with a fully-qualified type is still
    // found. It was not, and a mutation declaring `private
    // dev.matswuuu.simulator.beeswarm.effect.BssFieldEffectService fieldEffectService;` therefore
    // slipped past the unread sweep entirely - the same invisible field, reached by writing the type
    // out instead of importing it.
    private static final Pattern DECLARED_FIELD =
            Pattern.compile("^(?:(?:public|protected|private|static|final|transient|volatile)\\s+)*"
                    + "([\\w.]+)\\s+(\\w+)\\s*;");

    /**
     * Every field the composition root declares, by name, in declaration order.
     *
     * <p>The module's whole private state, which today is fourteen services and nothing else. Read
     * from source by the same pattern the three handed-out services are read with - a declared field
     * is modifiers, a simple type name, then the field's own name - so this does not silently skip a
     * field whose type it was never told about.
     *
     * <p>A multi-line field declaration would be missed, and that is the one shape this cannot see.
     * {@link #theModuleIsTheBundleAndHoldsExactlyTheThreeServicesTheRecordHeld()} would then report
     * a shorter inventory and fail, so a miss is loud rather than silent.
     */
    public static List<String> declaredFields() {
        List<String> names = new ArrayList<>();
        for (String line : readSource(MODULE_FILE).split("\n")) {
            Matcher field = DECLARED_FIELD.matcher(line.strip());
            if (field.matches()) {
                names.add(field.group(2));
            }
        }
        if (names.isEmpty()) {
            throw new IllegalStateException("No field declarations found in " + MODULE_FILE
                    + ". This would make every read assertion in this class vacuously pass.");
        }
        return names;
    }

    /**
     * The service types the composition root hands out - two of the record's old three components.
     *
     * <p><b>Not {@code "BssBadgeService"} any more, and that is the replacement for the count.</b> A
     * list of types is what {@link #handedOutServices()} matches the module's text against, so
     * leaving the deleted class's simple name here would not fail while the class is gone - it would
     * simply match nothing, and {@link #theBadgePackageIsGoneAndNoCodeInTheTreeNamesABadge()} is the
     * test that fails if the package comes back. The type was a class reference before; it is a
     * string literal now because a test cannot take a class reference to a deleted class, which is
     * the same reason {@code BssConfigPrefixBindingTest.BADGE_PREFIX} is a constant rather than
     * {@code BssBadgeConfig.class}.
     *
     * <p>Simple names because they are matched against the file's text. That is also a tripwire: a
     * field declared with an import of a same-named class from somewhere else would be read as one of
     * these, and no accidental edit in this repository can arrange that.
     */
    private static final List<String> HANDED_OUT_TYPES = List.of(
            BssEquipment.class.getSimpleName(),
            "ServerBeeEntityController");

    /**
     * How many places in {@code src/main} READ the named field, as opposed to declaring or assigning
     * it.
     *
     * <p>A source sweep rather than a reflection sweep because a reader is a <em>read</em>, and
     * reflection cannot tell {@code this.equipmentService} from the declaration that made it exist.
     * Reading the text finds exactly the thing being claimed.
     *
     * <p><b>Comments and string literals are stripped first</b>, and that is the strengthening over
     * the sweep this replaced: that one counted the raw substring {@code .name()} and so was
     * satisfied by a commented-out reader - the {@code badgeService} registration this class used to
     * sweep is exactly that mutation having passed. {@code // module.badgeService().register(player);}
     * is not a reader today and would not be one here.
     *
     * <p>A line that is the field's declaration, a statement that assigns it, or the body of its
     * accessor does not count as a read. All three are one-liners in this file by convention, which
     * is why a line-based filter is enough: {@code private BssEffectService effectService;},
     * {@code this.effectService = new BssEffectService(...)} and {@code return this.effectService;}
     * are each one line, and a future edit that wrapped an assignment across two lines would be
     * caught by the inventory assertion rather than silently counted as a read.
     *
     * <p><b>Two of the four exclusions were found by mutations, not by reading</b>, and both are
     * recorded here so the next person does not have to rediscover them:
     *
     * <ul>
     *   <li><em>The accessor body.</em> With only the declaration and the assignment excluded,
     *       commenting out {@code module.badgeService().register(simulatorPlayer);} left
     *       {@code return this.badgeService;} as the only mention left in the tree, so the badge
     *       service still read as read and
     *       {@link #theOnlyServiceTheModuleHoldsWithNoReaderIsTheEquipment()} passed — a service
     *       whose only "reader" was its own getter. An accessor exists to be called; its own body is
     *       not a call. The badge field and its accessor are gone, so the exclusion is now carried
     *       by {@code effectService()} and the others rather than demonstrated by a live case.</li>
     *   <li><em>The bare identifier.</em> With a dotted needle ({@code .equipmentService}), adding
     *       {@code System.out.println(equipmentService)} to {@code postInit()} left the dotted form
     *       absent from the tree and the same assertion passed. A bare read is what most readers
     *       inside the owning class look like, so a needle that demands a receiver can only ever see
     *       the reads from other classes — which is the narrower question, not the one being
     *       asked.</li>
     * </ul>
     *
     * <p><b>And one hazard this cannot remove, which a mutation found.</b> A bare identifier is not
     * qualified by its declaring class, so a field of the <em>same name</em> in an unrelated class
     * counts as a reader. Declaring {@code private BssFieldEffectService fieldEffectService;} in the
     * composition root — unread, exactly the lie the rule exists to catch — leaves this assertion
     * passing, because {@code BoosterStructureService} has had a field of that name all along and
     * its three reads are counted. This is reported rather than papered over: "some class
     * somewhere mentions this identifier" is not "the module's field is read", and no source sweep
     * can tell the two apart.
     *
     * <p>The one mitigation available is the one already applied once: {@code equipmentService} was
     * named for exactly this reason — the record's {@code equipment} collided with
     * {@code BeeSwarmPlayerDocument.equipment}, an unrelated {@code EnumMap}, and the collision made
     * the equipment service read as read. <b>Give a module field a name nothing else in
     * {@code src/main} uses.</b>
     *
     * <p>The narrower, collision-proof half of the rule is
     * {@link #noServiceThePlayerInitializerReadsAnyLonger()}, which
     * uses a dotted needle and excludes the module's own file — a qualified call on the module, which
     * no unrelated class can fake.
     */
    public static int productionReadsOf(String fieldName) {
        return countReads(fieldName);
    }

    /**
     * How many places {@code BeeSwarmPlayerInitializer}'s CODE mentions the named module field.
     *
     * <p><b>The initializer, and not "every file but the module's",</b> — which is what an earlier
     * revision of this helper swept. Two mutations found the difference. Naming the receiver class
     * makes the needle unqualified, because the initializer declares no fields of its own and
     * therefore every occurrence in its code IS a reference to a module service. Sweeping "every file
     * but the module's" instead counted three reads of {@code structureService} in
     * {@code StructureNpcPlacer} and two of {@code effectService} in {@code BssFieldEffectService} —
     * unrelated fields that happen to share a name — and asserted a claim it could not see.
     *
     * <p>The initializer is also the right scope for the rule as stated: the composition root hands
     * out three services <em>for the player initializer</em>, which is what the whole bundle is for,
     * and it is the only class in {@code src/main} holding a reference to the module.
     */
    public static int initializerReadsOf(String fieldName) {
        String code = stripCommentsAndStrings(readSource(INITIALIZER_FILE));
        Matcher occurrence = Pattern.compile("\\b" + Pattern.quote(fieldName) + "\\b")
                .matcher(code);
        int reads = 0;
        while (occurrence.find()) {
            reads++;
        }
        return reads;
    }

    private static int countReads(String fieldName) {
        // The identifier on its own, with word boundaries - NOT a dotted needle. A mutation that gave
        // the equipment service a reader as `System.out.println(equipmentService)` left the
        // `.equipmentService` form absent from the whole tree and this assertion passed; a bare read
        // is the shape most readers take inside the module that owns the field, so a needle that
        // requires a receiver can only ever see the reads from other classes.
        Pattern identifier = Pattern.compile("\\b" + Pattern.quote(fieldName) + "\\b");
        String declaration = " " + fieldName + ";";
        String assignment = "this." + fieldName + " =";
        String accessorBody = "return this." + fieldName + ";";
        // A zero-argument method declaration, as opposed to a call of one. Distinguished by the line
        // ending in an opening brace and containing no `=`: `module.badgeService();` ended in `);`
        // and `badgeService() {` was the only shape in this repository that ends in `() {`. The
        // accessors this filter is still there for are `effectService()` and its siblings.
        Pattern accessorDeclaration = Pattern.compile("^[^=]*\\b" + Pattern.quote(fieldName)
                + "\\s*\\(\\s*\\)\\s*\\{\\s*$");
        int reads = 0;
        for (Path file : mainSources()) {
            for (String line : codeLines(file)) {
                String trimmed = line.strip();
                if (trimmed.endsWith(declaration)
                        || trimmed.startsWith(assignment)
                        || trimmed.equals(accessorBody)
                        || accessorDeclaration.matcher(trimmed).matches()) {
                    continue;
                }
                Matcher occurrence = identifier.matcher(trimmed);
                while (occurrence.find()) {
                    reads++;
                }
            }
        }
        return reads;
    }

    /**
     * One file's lines with comments and string literals blanked out.
     *
     * <p>A read that cannot be found is a failure here, not an empty result: a sweep that quietly
     * read nothing would turn every assertion above into a vacuous pass, which is the one failure
     * mode this whole class is written against.
     */
    private static List<String> codeLines(Path file) {
        try {
            return List.of(stripCommentsAndStrings(Files.readString(file)).split("\\n", -1));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }

    /**
     * Every {@code .java} file under {@code src/main/java/…/beeswarm}, or nothing — an empty
     * result would turn every assertion above into a vacuous pass.
     */
    /**
     * Every field type the composition root declares, by simple name, in declaration order.
     *
     * <p>The other half of {@link #declaredFields()}, and the only mechanism that can answer "does
     * the module hold a field <em>of this type</em>" for a type nothing here has seen before. It
     * exists because four subsystem wiring tests ask precisely that, and answering it by field NAME
     * would be vacuous for each of them: {@code declaredFields()} cannot contain
     * {@code phenomenonService} by accident, so asserting its absence proves nothing.
     */
    public static List<String> declaredFieldTypes() {
        List<String> types = new ArrayList<>();
        for (String line : readSource(MODULE_FILE).split("\\n")) {
            Matcher field = DECLARED_FIELD.matcher(line.strip());
            if (field.matches()) {
                types.add(simpleName(field.group(1)));
            }
        }
        if (types.isEmpty()) {
            throw new IllegalStateException("No field declarations found in " + MODULE_FILE
                    + ". This would make every read assertion in this class vacuously pass.");
        }
        return types;
    }

    /** The declared type without its package, so an import and a fully-qualified name both match. */
    private static String simpleName(String declaredType) {
        int lastDot = declaredType.lastIndexOf('.');
        return lastDot < 0 ? declaredType : declaredType.substring(lastDot + 1);
    }

    public static List<Path> mainSources() {
        Path root = Path.of("src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!Files.isDirectory(root)) {
            root = Path.of("plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        try (var files = Files.walk(root)) {
            List<Path> found = files.filter(path -> path.toString().endsWith(".java")).toList();
            if (found.isEmpty()) {
                throw new IllegalStateException("No .java files under " + root + ". These assertions "
                        + "sweep the tree because nothing can invoke registerBeans() without a live "
                        + "server; an empty sweep would pass everything.");
            }
            return found;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot walk " + root, e);
        }
    }

    /**
     * Replaces every comment and every string/character literal with spaces, preserving offsets so
     * line-based filters still work.
     *
     * <p>A regex cannot do this correctly on its own — {@code "/*"} inside a string, {@code //}
     * inside a char literal — so it is a hand-written scan with a small state machine. A test that
     * decides what counts as code by guessing is a test whose answer depends on the guess.
     */
    public static String stripCommentsAndStrings(String source) {
        StringBuilder out = new StringBuilder(source.length());
        int i = 0;
        int n = source.length();
        while (i < n) {
            char c = source.charAt(i);
            char next = i + 1 < n ? source.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                while (i < n && source.charAt(i) != '\n') {
                    out.append(' ');
                    i++;
                }
            } else if (c == '/' && next == '*') {
                while (i < n && !(source.charAt(i) == '*' && i + 1 < n && source.charAt(i + 1) == '/')) {
                    out.append(source.charAt(i) == '\n' ? '\n' : ' ');
                    i++;
                }
                out.append("  ");
                i = Math.min(n, i + 2);
            } else if (c == '"' || c == '\'') {
                char quote = c;
                out.append(' ');
                i++;
                while (i < n && source.charAt(i) != quote) {
                    if (source.charAt(i) == '\\') {
                        out.append("  ");
                        i += 2;
                        continue;
                    }
                    out.append(source.charAt(i) == '\n' ? '\n' : ' ');
                    i++;
                }
                if (i < n) {
                    out.append(' ');
                    i++;
                }
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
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
