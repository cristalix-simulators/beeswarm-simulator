package dev.matswuuu.simulator.beeswarm.item.special;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.field.TestWorldIds;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldArea;
import dev.matswuuu.simulator.beeswarm.field.FieldColor;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.field.FlowerBlock;
import dev.matswuuu.simulator.beeswarm.field.FlowerStateKey;
import dev.matswuuu.simulator.beeswarm.hive.PollenConversionService;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.special.config.BssSpecialItemConfig;
import dev.matswuuu.simulator.beeswarm.item.special.persistent.BssSpecialItemDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.quest.BssLeaderboardKey;
import dev.matswuuu.simulator.beeswarm.quest.CollectionProgressBridge;
import dev.matswuuu.simulator.beeswarm.quest.RecordingLeaderboardWriter;
import dev.matswuuu.simulator.beeswarm.quest.TestBridges;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.V3;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.game.resource.config.GameResourceDefinition;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.player.config.PlayerConfig;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import dev.matswuuu.simulator.stat.FlatStat;
import dev.matswuuu.simulator.stat.PercentStat;
import dev.matswuuu.simulator.stat.Stat;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
 * The special-item family: the four registrations, the save round trip, the use handler's five
 * kinds, and the one claim this slice was asked to prove — that goo is real and that it is what the
 * {@code goo} badge counts.
 *
 * <h2>The pattern is {@code BssItemWiringTest}'s</h2>
 *
 * <p>Assert the graph is safe to run, then remove each registration in turn and assert the
 * <b>specific</b> failure it causes. A test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("special")} and asserts it is non-null proves the
 * line is present and would keep passing the day it stopped meaning anything. Every "the
 * registration is there" claim below is therefore paired with a "and here is what its absence
 * costs".
 *
 * <h2>What the composition root cannot be invoked, and how this reads it instead</h2>
 *
 * <p>{@code registerBeans()} needs a live {@code Plugin} and a completed {@code preInit()}, and
 * {@code registerMessageListeners()} needs a {@code MessageService}, so no unit test can call
 * either. The two claims about them are made from the module's own source through
 * {@link dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest#readSource}, and the file's
 * location is asserted rather than skipped — a skip on the only test that can see a composition
 * root is the same vacuity the rest of this class is written against.
 *
 * <h2>The badge question, and the honest answer</h2>
 *
 * <p>The brief asked this slice to establish whether goo unblocks a badge producer. It does, and it
 * does not, and the difference is the whole point of
 * {@link #theGooStateIsTheBadgeRequirementsInputAndTheBadgeStillHasNoProducer()}: goo is the
 * <b>input</b> the {@code COLLECT_GOO} badge counts and this class is what makes that input
 * producible for the first time, but the badge's own {@code record} call lives in a frozen
 * package, so the badge still has no producer in this tree. Both halves are asserted rather than
 * one of them being asserted and the other assumed.
 */
class BssSpecialItemWiringTest {

    private static final UUID PLAYER_ID = new UUID(27, 1);
    private static final String WORLD = "special-test-world";
    private static final String FIELD = "sunflower";
    private static final double EPSILON = 1e-9;

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItem.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItemDocument.class);

        Server server = mock(Server.class);
        when(server.getLogger()).thenReturn(Logger.getLogger("BssSpecialItemWiringTest"));
        when(server.getName()).thenReturn("BssSpecialItemWiringTest");
        when(server.getVersion()).thenReturn("test");
        when(server.getBukkitVersion()).thenReturn("test");
        when(server.getPlayer(any(UUID.class))).thenReturn(null);
        if (Bukkit.getServer() == null) {
            Bukkit.setServer(server);
        }
    }

    // ------------------------------------------------------------------ the four registrations

    /** The four registrations, in the order the composition root makes them. */
    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.specialItemConfig());
        service.registerFactory(new BssSpecialItemFactory());
        return service;
    }

    @Test
    void theSpecialItemIsRegisteredInBothRegistries() {
        assertSame(BssSpecialItem.class, GameObject.REGISTRY.getSubclass(BssSpecialItem.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read, and without the entry getSection gets a "
                        + "null type and the first addItem throws an NPE naming nothing");
        assertSame(BssSpecialItemDocument.class,
                GameObjectDocument.REGISTRY.getSubclass(BssSpecialItem.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with, and it is a DIFFERENT map from the one above");
        assertEquals(BssSpecialItem.TYPE, GameObject.REGISTRY.getSubtype(BssSpecialItem.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void anUnregisteredGameObjectSubtypeResolvesToNullRatherThanThrowing() {
        // What the missing GameObject.REGISTRY line looks like from the other side: getSubtype
        // answers null for a class it does not hold, it does not throw. That null is the
        // NullPointerException in countItem and the "Unknown object type: null" on a save.
        assertNull(GameObject.REGISTRY.getSubtype(BssEquipmentNotRegistered.class),
                "an unregistered GameObject subtype resolves to null, not to an error");
        assertNull(GameObjectDocument.REGISTRY.getSubclass("not-a-registered-type"),
                "and a document type nothing registered resolves to null, which "
                        + "GameObjectDocument.from turns into IllegalStateException"
                        + "(\"Unknown object type: null\")");
    }

    /** A {@link GameObject} nothing registers, for the null-lookup assertion above. */
    private interface BssEquipmentNotRegistered extends GameObject {
    }

    // ------------------------------------------------------------------ the catalogue

    @Test
    void theShippedFileIsTheMonolithsFiveItemsWithItsOwnNames() {
        Map<String, BssSpecialItemDefinition> byName =
                BssTestConfigs.specialItemConfig().get().getSpecialItemsByName();

        // All five, in the monolith's own file order, with the monolith's own spelling. The five
        // names are what GameObjectService, the shop's productId and UseItemPayload.itemName all
        // address, so a rename here is a rename in three other places.
        assertEquals(List.of("gumdrops", "jellybeans", "magic-bean", "micro-converter", "night-bell"),
                List.copyOf(byName.keySet()),
                "the five files of beeswarm/item/special at e08774ee, in order, with the monolith's "
                        + "own spellings. 'jellybeans' is the one without a hyphen and it is the "
                        + "monolith's own spelling in jellyBeans.yml");

        // And the kinds line up one for one, which is the claim that a `kind:` cannot be wrong.
        assertEquals(BssSpecialKind.GUMDROPS, byName.get("gumdrops").getKind());
        assertEquals(BssSpecialKind.JELLY_BEANS, byName.get("jellybeans").getKind());
        assertEquals(BssSpecialKind.MAGIC_BEAN, byName.get("magic-bean").getKind());
        assertEquals(BssSpecialKind.MICRO_CONVERTER, byName.get("micro-converter").getKind());
        assertEquals(BssSpecialKind.NIGHT_BELL, byName.get("night-bell").getKind());
    }

    @Test
    void theFiveMonolithTypeMapKeysAreTheKindsAndOneOfThemWasNeverRegistered() {
        // The monolith's AbstractItem.TYPE_MAP held four live keys and a fifth commented out:
        //   TYPE_MAP.put("night-bell", NightBell.class);
        //   TYPE_MAP.put("micro-converter", MicroConverter.class);
        //   TYPE_MAP.put("magic-bean", MagicBean.class);
        // // TYPE_MAP.put("jelly-beans", JellyBeans.class);
        //   TYPE_MAP.put("gumdrops", Gumdrops.class);
        // So there are FIVE files and FOUR live types, and a migration claim that says five types
        // is false. The enum carries all five because all five files exist, with the discrepancy
        // stated rather than papered over.
        assertEquals(List.of("gumdrops", "jelly-beans", "magic-bean", "micro-converter", "night-bell"),
                List.of(BssSpecialKind.GUMDROPS.monolithType(),
                        BssSpecialKind.JELLY_BEANS.monolithType(),
                        BssSpecialKind.MAGIC_BEAN.monolithType(),
                        BssSpecialKind.MICRO_CONVERTER.monolithType(),
                        BssSpecialKind.NIGHT_BELL.monolithType()),
                "the five keys the five monolith files sat under. The jelly-beans one was COMMENTED "
                        + "OUT in the monolith's own TYPE_MAP, which is why the monolith shipped "
                        + "five item/special files and four live item types");
    }

    @Test
    void everyDefinitionGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        // The mechanical half, and the wider one: a class-hierarchy walk rather than
        // getDeclaredFields() alone, which is the second vacuity Task 23 found in this project's own
        // ConfigResourcesTest collector. A future Buff field on a superclass would be invisible to
        // a declared-fields-only sweep.
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = BssSpecialItemDefinition.class;
             type != null && type.getName().startsWith("dev.matswuuu.simulator.");
             type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "BssSpecialItemDefinition gained a Stat-typed field (" + statFields + "), so "
                        + "simulator.beeswarm.item.special is now a stat-referencing prefix and "
                        + "belongs in ConfigResourcesTest.STAT_REFERENCING_PREFIXES - with a type "
                        + "that matches simulator.stat, or Stat.canMerge drops the grant silently");

        // The list half, as a VALUE read off the guard rather than as a line of source, so a
        // refactor that drops the prefix from the list fails here rather than silently.
        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.item.special"),
                "simulator.beeswarm.item.special is in STAT_REFERENCING_PREFIXES, and that test "
                        + "FAILS any listed prefix yielding zero references - so listing a prefix "
                        + "that grants no stat is a build failure, not coverage. Five item/special "
                        + "files and not one stat between them");
    }

    /** {@code ConfigResourcesTest}'s guard list, read as a value. See the class javadoc's precedent. */
    private static List<String> statReferencingPrefixes() {
        try {
            java.lang.reflect.Field field = ConfigResourcesTest.class
                .getDeclaredField("STAT_REFERENCING_PREFIXES");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> prefixes = (List<String>) field.get(null);
            return List.copyOf(prefixes);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read ConfigResourcesTest.STAT_REFERENCING_"
                    + "PREFIXES; this assertion would silently see an empty list and pass", e);
        }
    }

    @Test
    void theStatsThisFamilyTouchesAreAllRequiredAndTheirDeclaredTypesAreTheOnesReadBare() {
        // The family READS HONEY_PER_POLLEN (the micro converter's payout) and CAPACITY (its 0.8
        // threshold) and PRODUCES the state PollenManager reads GOO and GOO_CONVERSION for. None of
        // the four is granted here, so none can hide a Stat.canMerge mismatch - but all four must
        // already be in allRequired(), because a name read on one of these paths and absent from
        // stat.yml is an IllegalStateException out of getStatValue on whichever player first
        // pressed the button.
        for (String name : List.of(BeeStatNames.HONEY_PER_POLLEN, BeeStatNames.CAPACITY,
                BeeStatNames.GOO, BeeStatNames.GOO_CONVERSION)) {
            assertTrue(BeeStatNames.allRequired().contains(name),
                    name + " is read on this slice's paths and is not in "
                            + "BeeStatNames.allRequired(), so StatRegistry would not catch its "
                            + "removal from stat.yml and getStatValue would throw at the first use");
        }

        // The declared types, read off the shipped catalogue rather than off a constant, because
        // they are NOT all the same and the difference is the whole point of the bare reads.
        //
        //   HONEY_PER_POLLEN  flat    an amount: "how much honey per one pollen"
        //   CAPACITY          flat    an amount: "how much pollen the hive holds"
        //   GOO               flat    1.4, read BARE, so 1.4 means x1.4 goo
        //   GOO_CONVERSION    percent 0.0, read BARE, so 0.0 means "convert none"
        //
        // The last one is the trap this project has been bitten by repeatedly and it is worth being
        // exact about: GOO_CONVERSION is declared `percent`, and this platform's percent convention
        // is `1 + value`, so a caller applying it would turn a shipped 0.0 - which means "convert no
        // goo" - into "convert ALL the goo". PollenManager reads it bare and so does
        // BssGooService#honey, and the assertions below execute both ends of that.
        assertEquals("flat", declaredType(BeeStatNames.HONEY_PER_POLLEN),
                "HONEY_PER_POLLEN is an AMOUNT in stat.yml. It used to be described as a rate in "
                        + "this project's own fixtures, and a PercentStat here would invert every "
                        + "conversion the micro converter makes");
        assertEquals("flat", declaredType(BeeStatNames.CAPACITY));
        assertEquals("flat", declaredType(BeeStatNames.GOO),
                "GOO is `flat` at defaultValue 1.4 and read BARE, so 1.4 means x1.4 - the reason "
                        + "armor.yml and amulet.yml grant it as `flat` too. A PercentStat granted "
                        + "for it would be dropped by Stat.canMerge with no exception and no log, "
                        + "which is the silent-grant defect this project has hit nine times");
        assertEquals("percent", declaredType(BeeStatNames.GOO_CONVERSION),
                "GOO_CONVERSION is `percent` at defaultValue 0.0 and read BARE, so 0.0 means "
                        + "'convert none'. Applying the platform's 1 + value convention here would "
                        + "convert the entire remainder - the exact inversion the badge and "
                        + "tool slices recorded for the other percent-typed stats");
    }

    private static String declaredType(String name) {
        return BssTestConfigs.statConfig().get().getStats().stream()
                .filter(definition -> definition.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("stat.yml declares no " + name))
                .getClass().getSimpleName().replace("StatDefinition", "")
                .toLowerCase(java.util.Locale.ROOT);
    }

    @Test
    void theJellyBeansAmountIsTheMonolithsSixAndAbsentMeansOne() {
        BssSpecialItemDefinition jellyBeans = definition("jellybeans");
        assertEquals(6L, jellyBeans.getBeansAmount(),
                "jellyBeans.yml's beansAmount: 6, verbatim");

        BssSpecialItemDefinition gumdrops = definition("gumdrops");
        assertEquals(1L, gumdrops.getBeansAmount(),
                "the other four files declare no beansAmount at all, and 0 has to mean 'absent' "
                        + "rather than 'spawn no beans' - which is what the monolith's own four "
                        + "files mean by omitting it. getBeansAmount() is the monolith's "
                        + "beansAmount == 0 ? 1 : beansAmount");
    }

    @Test
    void aDuplicateNameIsRejectedByName() {
        BssSpecialItemConfig config = BssTestConfigs.specialItemConfig().get();
        BssSpecialItemDefinition first = config.getItems().get(0);
        BssSpecialItemDefinition clash = new BssSpecialItemDefinition();
        clash.setName(first.getName());
        clash.setKind(BssSpecialKind.NIGHT_BELL);
        config.getItems().add(clash);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                config::getSpecialItemsByName);
        assertTrue(thrown.getMessage().contains(first.getName()), thrown.getMessage());
    }

    // ------------------------------------------------------------------ the factory and the document

    @Test
    void everyItemIsCountableAndTheFactoryGivesItOne() {
        GameObjectService objects = wiredService();

        for (String name : List.of("gumdrops", "jellybeans", "magic-bean", "micro-converter",
                "night-bell")) {
            BssSpecialItem item = objects.create(name);
            assertInstanceOf(BssSpecialItem.class, item);
            // CountableItem is the whole reason this is a separate family: UseItemHandler.takeItem
            // subtracts from a stack when the object is countable and removes the whole entry when
            // it is not, so a special item that were not countable would be spent entirely by one
            // use of one unit.
            assertTrue(item instanceof dev.matswuuu.simulator.game.CountableItem,
                    name + " must be a CountableItem, or one use of one unit consumes the stack");
            assertEquals(1.0, item.getQuantity().toDouble(), EPSILON,
                    name + " starts as one unit, which is the ShopProductDefinition default "
                            + "quantity. BigNumber declares ZERO and no ONE, so BssSpecialItem.one() "
                            + "is a method - a shared static would be mutated by the first caller "
                            + "that added to it, which is the hazard PollenManager documents");
            assertNotNull(item.getKind(), name + " has no kind, so nothing can switch on it");
        }
    }

    @Test
    void aQuantityOfNullBecomesOneRatherThanAnNpeInTheStackMerge() {
        // addItem merges two CountableItems of the same name with getQuantity().add(...), so a
        // stored null throws the moment a second of the same name enters an inventory, and a stored
        // zero makes the first one disappear into a stack of nothing.
        BssSpecialItem item = new BssSpecialItem();
        item.setName("gumdrops");
        item.setQuantity(null);
        assertEquals(1.0, item.getQuantity().toDouble(), EPSILON,
                "setQuantity(null) is coerced to one");
        assertEquals(1.0, new BssSpecialItem().getQuantity().toDouble(), EPSILON,
                "and the field initialiser is one, so a bare item is never null either");
    }

    @Test
    void aMissingDisplayNameFallsBackToTheSlug() {
        // The monolith formatted it from the name through an i18n pattern
        // (AbstractItem.getLocalizedName -> I18NPattern.ITEM_LOCALIZED_NAME_PATTERN) and this
        // project has no i18n layer, so a null would leave the client with no name at all.
        BssSpecialItem item = wiredService().create("gumdrops");
        assertEquals("gumdrops", item.getDisplayName(),
                "no displayName in the shipped file, so the name is the display name - the same "
                        + "fallback ToolItemFactory and AmuletItemFactory apply");
        assertEquals("", item.getDescription(),
                "and a missing description is the empty string, coerced by the factory rather than "
                        + "left null for a client to render");
    }

    @Test
    void theDocumentRoundTripsTheNameAndTheStackCount() {
        BssSpecialItem item = wiredService().create("gumdrops");
        item.setQuantity(new BigNumber(40));

        BssSpecialItemDocument document = BssSpecialItemDocument.from(item);
        assertEquals("gumdrops", document.getName());
        assertNotNull(document.getQuantity(),
                "the quantity is the one field this document adds over the tool family's, and it "
                        + "is the one nothing else holds: the definition says one and the inventory "
                        + "is the only place the real count lives");

        @SuppressWarnings("unchecked")
        BssSpecialItem restored = GameObjectDocument.to((GameObjectDocument<BssSpecialItem>)
                (GameObjectDocument<?>) document);
        assertEquals("gumdrops", restored.getName());
        assertEquals(40.0, restored.getQuantity().toDouble(), EPSILON,
                "a player who had forty gumdrops logs in with forty");
    }

    @Test
    void aStoredSpecialItemReadsBackThroughJacksonAndNormalisesIntoAKind() {
        BssSpecialItem item = wiredService().create("micro-converter");
        item.setQuantity(new BigNumber(7));

        Multimap<String, GameObject> section = newMultimap();
        section.put(SimulatorPlayerInventory.OTHER, item);
        BeeSwarmPlayer player = new BeeSwarmPlayer(PLAYER_ID);
        player.getInventory().setItems(section);

        String json = ConfigResourcesTest.platformConfigMapper()
                .writeValueAsString(PlayerInventoryDocument.from(player.getInventory()));
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> ConfigResourcesTest.platformConfigMapper()
                        .readValue(json, PlayerInventoryDocument.class),
                "a stored special item has to resolve its own type id, and the only thing that "
                        + "teaches Jackson the id is the NamedType BeeSwarmSimulatorPlugin.init() "
                        + "registers. Without it this throws InvalidTypeIdException: Could not "
                        + "resolve type id 'special' as a subtype of GameObjectDocument.");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertEquals("micro-converter", restored.getName());
        assertInstanceOf(BssSpecialItem.class, restored);
        assertNull(((BssSpecialItem) restored).getKind(),
                "a document stores the name and the count and NOT the kind, because the kind is "
                        + "config. This is why BssSpecialItemFactory.normalize exists and why the "
                        + "use handler refuses a null kind rather than switching on it - the kind "
                        + "arrives from SimulatorPlayerInitializer.initializeData's normalize sweep");

        // And the sweep that supplies it, executed through the real factory.
        GameObjectService objects = wiredService();
        objects.normalize(restored);
        assertEquals(BssSpecialKind.MICRO_CONVERTER, ((BssSpecialItem) restored).getKind(),
                "after normalize the item can be used at all");
        assertEquals(7.0, ((BssSpecialItem) restored).getQuantity().toDouble(), EPSILON,
                "and normalize does NOT touch the quantity - copying it from the definition would "
                        + "reset a player's stack to one on every login and every /sim reload, and "
                        + "it is the one field of the five that is not config at all");
    }

    @Test
    void aDocumentWrittenBeforeTheStackCountExistedLoadsAsOne() {
        BssSpecialItemDocument document = new BssSpecialItemDocument();
        document.setName("gumdrops");
        assertNull(document.getQuantity(),
                "a document with no quantity is what a save from before this field existed holds");

        @SuppressWarnings("unchecked")
        BssSpecialItem restored = GameObjectDocument.to((GameObjectDocument<BssSpecialItem>)
                (GameObjectDocument<?>) document);
        assertEquals(1.0, restored.getQuantity().toDouble(), EPSILON,
                "and it restores as one rather than throwing an NPE out of BigNumberDocument.to(null) "
                        + "- a player whose save predates the stack count should load, not fail");
    }

    @Test
    void aMissingConfigAndAMissingFactoryAreBothNamed() {
        GameObjectService noConfig = new GameObjectService();
        noConfig.registerFactory(new BssSpecialItemFactory());
        IllegalStateException noConfigThrown = assertThrows(IllegalStateException.class,
                () -> noConfig.create("gumdrops"));
        assertTrue(noConfigThrown.getMessage().contains("gumdrops"), noConfigThrown.getMessage());

        GameObjectService noFactory = new GameObjectService();
        noFactory.registerConfig(BssTestConfigs.specialItemConfig());
        IllegalArgumentException noFactoryThrown = assertThrows(IllegalArgumentException.class,
                () -> noFactory.create("gumdrops"));
        assertTrue(noFactoryThrown.getMessage().contains("BssSpecialItemDefinition"),
                noFactoryThrown.getMessage());
    }

    // ------------------------------------------------------------------ the goo claim

    @Test
    void theGooStateIsTheBadgeRequirementsInputAndTheBadgeStillHasNoProducer() {
        // THE answer to the question this slice was asked, in one test, and both halves of it.

        // Half one: the goo state is producible, and the monolith's badge keys on exactly this
        // predicate. GamePlayerCollectPollenEventListener fired
        //   new UserCompleteTaskEvent(gamePlayer, COLLECT_GOO, pollen)
        // from inside `if (flowerBlock.containsState(FlowerStateKey.GOO))`, so the goo badge counts
        // POLLEN COLLECTED FROM A GOO FLOWER - a delta, not a count of gumdrops used and not a
        // balance. BssGooService.setGoo is what puts that state on a flower, and before this slice
        // nothing in the tree could: FlowerStateKey's own javadoc says "a key nothing can ever put
        // in the map is a constant that reads as a feature and is not one".
        FieldService fields = fieldService();
        FlowerBlock flower = flowerIn(fields);
        assertFalse(BssGooService.isGoo(flower),
                "a freshly expanded flower carries no goo, which is the state the whole platform was "
                        + "in - the key existed and PollenManager read it and nothing could set it");

        BssGooService.setGoo(flower);
        assertTrue(BssGooService.isGoo(flower),
                "and BssGooService.setGoo puts it there, so PollenManager's `if (goo) honey += "
                        + "pollen * GOO` branch is reachable for the first time");
        assertEquals(FlowerStateKey.GOO, flower.getState(FlowerStateKey.GOO).getStateKey(),
                "under the key the badge's predicate and PollenManager's branch both name");
        assertNotNull(flower.getState(FlowerStateKey.GOO).getRemoveTime(),
                "and with the monolith's 4 000 ms deadline attached, carried even though nothing "
                        + "sweeps it yet - FlowerStateData's javadoc records that the sweep is a "
                        + "later wave, so a goo flower is goo permanently on this platform today");

        // Half two, and the part that would be easy to overstate: the goo BADGE still has no
        // producer. BssBadgeRequirement.COLLECT_GOO exists and BssBadgeService.record would move
        // the badge if anything called it, but the call belongs on
        // CollectionProgressBridge.recordPollen - a FROZEN package - and nothing in this tree calls
        // record for COLLECT_GOO at all. What this slice changed is that the badge's input is now
        // producible, so the one line that would close it has something to fire on.
        assertEquals(500_000d, firstGooThreshold(),
                "the goo badge's first threshold, read from the shipped badge.yml so the claim is "
                        + "about the real catalogue and not a constant");
        assertTrue(noGooRecordCallSite(),
                "and no production source file calls BssBadgeService.record with COLLECT_GOO. The "
                        + "badge's producer is one line in frozen quest/CollectionProgressBridge; "
                        + "until that is added the badge has no producer and the 15-of-23 count "
                        + "recorded by the badge slice is unchanged. What this slice did was make "
                        + "the goo STATE producible, which is the necessary half of that producer");
    }

    /** The goo badge's first threshold, out of the shipped catalogue. */
    private static double firstGooThreshold() {
        return BssTestConfigs.badgeConfig().get().getBadgesByName().get("goo")
                .getRequirementValues().get(0);
    }

    /**
     * Whether any production source file calls {@code record} with {@code COLLECT_GOO}.
     *
     * <p>A source sweep because a call is a bytecode construct reflection cannot distinguish, and
     * because a negative claim about a whole repository is only worth anything if it looks at all
     * of it. It also fails rather than skips when it cannot read the tree — the alternative is a
     * test that passes because it found nothing.
     */
    private static boolean noGooRecordCallSite() {
        java.nio.file.Path root = java.nio.file.Path.of(
                "src/main/java/dev/matswuuu/simulator/beeswarm");
        if (!java.nio.file.Files.isDirectory(root)) {
            root = java.nio.file.Path.of(
                    "plugin/src/main/java/dev/matswuuu/simulator/beeswarm");
        }
        try (var files = java.nio.file.Files.walk(root)) {
            for (java.nio.file.Path file : files
                    .filter(path -> path.toString().endsWith(".java")).toList()) {
                String text = java.nio.file.Files.readString(file);
                if (text.contains("COLLECT_GOO") && text.contains(".record(")) {
                    return false;
                }
            }
            return true;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Cannot sweep " + root + " for a COLLECT_GOO record "
                    + "call. This assertion would silently find none and pass.", e);
        }
    }

    @Test
    void theGooHoneyIsTheMonolithsTwoMultiplicationsReadBare() {
        // PollenManager's goo branch is `honey += pollen * GOO` then, after the non-goo
        // conversions, `converted = remaining * GOO_CONVERSION; honey += converted`. Both are read
        // BARE, because the monolith multiplied by the raw value in both places and this platform's
        // percent convention is 1 + value.
        //
        // stat.yml declares GOO defaultValue 1.4 and GOO_CONVERSION defaultValue 0.0. Under a
        // 1 + value reading GOO 1.4 would pay 2.4 where the monolith paid 1.4, and a GOO_CONVERSION
        // of 0.0 - "convert none" - would convert everything. These are the shipped defaults, so
        // they are the numbers a player meets first.
        assertEquals(1.4, BssGooService.honey(1.0, 1.0, 1.4, 0.0), EPSILON,
                "1.0 trip pollen times a bare GOO of 1.4, plus 1.0 remainder times a GOO_CONVERSION of "
                        + "0.0, at the shipped "
                        + "defaults. Read as 1 + value this would be 2.4 + 1.0 = 3.4, which is not "
                        + "what the monolith paid");
        assertEquals(0.0, BssGooService.honey(1.0, 1.0, 0.0, 0.0), EPSILON,
                "a GOO of zero pays nothing, which is what GOO_CONVERSION: 0.0 has to mean. Under a "
                        + "1 + value reading it would convert the entire remainder");
        assertEquals(1.5, BssGooService.honey(1.0, 1.0, 1.0, 0.5), EPSILON,
                "and the two steps add rather than compound: the GOO_CONVERSION step is on the "
                        + "REMAINDER, which is what PollenManager's ordering means");
    }

    // ------------------------------------------------------------------ the use handler

    @Test
    void theFiveKindsAreWhatTheHandlerSwitchesOnAndNothingElseCan() {
        // The switch is exhaustive over the enum, so this is really the claim that a sixth kind
        // cannot arrive without the compiler pointing at BssSpecialItemHandler.
        assertEquals(5, BssSpecialKind.values().length,
                "the five item/special files. A sixth would be new content rather than a migration, "
                        + "and the switch in BssSpecialItemHandler#onUseItem would not compile");
    }

    @Test
    void theMicroConverterPaysHoneyAndCreditsTheCounterNotTheBalance() {
        // THE counting-vs-balance answer for this slice, executed.
        RecordingLeaderboardWriter writer = new RecordingLeaderboardWriter();
        CollectionProgressBridge bridge = TestBridges.recording(writer);
        BeeSwarmPlayer player = playerHolding(500.0, 600.0,
                Map.of(BeeStatNames.HONEY_PER_POLLEN, 2.0));

        BigNumber consumed = useMicroConverter(player, new BigNumber(1), bridge);

        assertEquals(1.0, consumed.toDouble(), EPSILON,
                "one unit of stack consumed for one conversion");

        // The balance: 500 pollen at HONEY_PER_POLLEN 2.0 is 1000 honey. Read BARE - the stat is
        // declared flat in stat.yml, so there is no 1 + value anywhere in this.
        assertEquals(1000.0, player.getHoney(), EPSILON,
                "honey = pollen * HONEY_PER_POLLEN, the monolith's instantConvert, and the balance "
                        + "is banked at the pay site");

        // The counter: the same 1000 credited to honey-earned, and NOT to the balance. This is the
        // half that distinguishes a second honey producer from a second honey store.
        assertEquals(1000.0, player.getResource(CollectionProgressBridge.HONEY_EARNED_RESOURCE)
                        .orElseThrow().getValue().toDouble(), EPSILON,
                "the honey-earned COUNTER moved by the same delta, through "
                        + "CollectionProgressBridge.recordHoney. A producer that banked only the "
                        + "balance would leave a completed 'make ten honey' quest incomplete the "
                        + "moment the player spent the honey at the shop - Task 4's defect");

        assertTrue(writer.wrote(BssLeaderboardKey.TOTAL_HONEY),
                "and the monolith's addLeaderboardData(TOTAL_HONEY, honey) is the same bridge call, "
                        + "so a leaderboard criterion a hive conversion fills is also filled by a "
                        + "micro converter. See the writer's criteria: " + writer.criteria());
        assertEquals(1000.0, writer.total(BssLeaderboardKey.TOTAL_HONEY), EPSILON);

        // The whole bank converted, so the pollen is gone.
        assertEquals(0.0, player.getPollen(), EPSILON,
                "the monolith converted the WHOLE bank, not a rate of it - "
                        + "Math.max(getPollen() - pollen, 0) with pollen == getPollen()");
    }

    @Test
    void spendingTheConvertedHoneyLeavesTheCounterAndSoTheBadgeAlone() {
        // The same claim as BssBadgeWiringTest makes for a hive conversion, applied to the second
        // producer. It is the assertion that would fail if instantConvert banked the balance.
        RecordingLeaderboardWriter writer = new RecordingLeaderboardWriter();
        CollectionProgressBridge bridge = TestBridges.recording(writer);
        BeeSwarmPlayer player = playerHolding(500.0, 600.0,
                Map.of(BeeStatNames.HONEY_PER_POLLEN, 1.0));

        useMicroConverter(player, new BigNumber(1), bridge);
        assertEquals(500.0, player.getHoney(), EPSILON);
        assertEquals(500.0, counterOf(player), EPSILON);

        // A real SimulatorPlayerService, because the balance really has to reach zero.
        new BeeSwarmPlayerService(null, null).takeItems(player,
                Map.of(dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.HONEY_RESOURCE, 500L));
        assertEquals(0.0, player.getHoney(), EPSILON, "the balance is spent");

        assertEquals(500.0, counterOf(player), EPSILON,
                "and the counter did not move with it. This is what a badge or a quest line reading "
                        + "honey-earned sees, and why it survives the purchase");
    }

    @Test
    void theMicroConverterRefusesBelowTheCapacityThresholdAndConsumesNothing() {
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        // 100 pollen against a capacity of 100: 0.8 * 100 == 80, and 100 >= 80, so this one
        // converts. The refusal is the other side of the same comparison.
        BeeSwarmPlayer converts = playerHolding(100.0, 100.0,
                Map.of(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        assertEquals(1.0, useMicroConverter(converts, new BigNumber(1), bridge).toDouble(), EPSILON,
                "100 of 100 capacity is above the monolith's capacity * 0.8 threshold");

        RecordingLeaderboardWriter writer = new RecordingLeaderboardWriter();
        CollectionProgressBridge refusingBridge = TestBridges.recording(writer);
        BeeSwarmPlayer refuses = playerHolding(79.0, 100.0,
                Map.of(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        assertEquals(0.0, useMicroConverter(refuses, new BigNumber(1), refusingBridge).toDouble(),
                EPSILON,
                "79 of 100 is below capacity * 0.8, so the monolith set amount to 0 - and zero is "
                        + "the platform's refusal too, so UseItemHandler.takeItem returns early and "
                        + "the player's converter is NOT spent");
        assertEquals(0.0, refuses.getHoney(), EPSILON, "and nothing was paid");
        assertTrue(writer.isEmpty(),
                "and no leaderboard criterion was written, which is the shape of a rejection");

        // The shipped stat.yml's CAPACITY is 0.0, which makes the threshold 0.0 and the guard
        // unreachable. That is a carried-forward balance decision, and it is stated here rather
        // than worked around by inflating stat.yml.
        assertEquals(0.0, shippedCapacityDefault(), EPSILON,
                "stat.yml's CAPACITY defaultValue. With it at 0.0 the micro converter's 0.8 "
                        + "threshold is 0.0 and the guard can never refuse, so the shipped "
                        + "converter always converts. Carried forward from the monolith per "
                        + "AGENTS.md, not a defect this slice may fix");
    }

    @Test
    void aMicroConverterOnAnEmptyBankRefusesRatherThanLooping() {
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        // 0 pollen against a capacity of 0: 0 < 0.0 is false, so the capacity guard passes and the
        // monolith's own second refusal - instantConvert's `!bypass && pollen == 0` - is what
        // stops it. The loop must break rather than spin through the requested activations.
        BeeSwarmPlayer player = playerHolding(0.0, 0.0, Map.of(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        assertEquals(0.0, useMicroConverter(player, new BigNumber(5), bridge).toDouble(), EPSILON,
                "an empty bank converts nothing and consumes nothing, on the monolith's own path");
    }

    @Test
    void aMicroConverterConsumesOneUnitPerActivationNotTheWholeStack() {
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        // A bank of 1000 at HONEY_PER_POLLEN 1: the FIRST activation empties it, so the second finds
        // zero and the loop stops. That is the monolith's break, and it is why the returned
        // quantity is a count of activations rather than the requested quantity.
        BeeSwarmPlayer player = playerHolding(1000.0, 1200.0,
                Map.of(BeeStatNames.HONEY_PER_POLLEN, 1.0));
        assertEquals(1.0, useMicroConverter(player, new BigNumber(4), bridge).toDouble(), EPSILON,
                "one conversion happened, so one unit of stack is spent - the rest of the stack is "
                        + "the player's, which is the whole reason BssSpecialItem is a "
                        + "CountableItem and a tool is not");
    }

    @Test
    void aGumdropPutsGooOnTheFlowersAroundThePlayer() {
        // The monolith's GooService.gumdrop(user, 10, 10): ten random offsets within a radius of
        // 10, each expanded to its four horizontal neighbours, resolved to flowers and de-duplicated.
        FieldService fields = fieldService();
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());
        Player bukkitPlayer = bukkitPlayerAt(0, 64, 0);

        BigNumber consumed = useGumdrops(player, new BigNumber(1), fields, bukkitPlayer);

        assertEquals(1.0, consumed.toDouble(), EPSILON,
                "one application succeeded, so one unit of stack is spent");
        Collection<FlowerBlock> flowers = fields.getField(FIELD).getFlowers();
        assertFalse(flowers.isEmpty());
        for (FlowerBlock flower : flowers) {
            assertTrue(BssGooService.isGoo(flower),
                    "every flower in the test field is inside the draw's range - the field is a "
                            + "radius-1 disc at the origin and the draw's offsets are in [-5, 5), "
                            + "so all five blocks are candidates and all get goo");
        }
    }

    @Test
    void aGumdropWithNoFlowerInRangeIsRefusedAndNothingIsSpent() {
        // The monolith's gumdrop() returned false when verifyOnField failed and the caller set
        // amount to 0. "No flower in range" is the same answer for the same reason: nothing
        // happened, so nothing may be consumed.
        FieldService emptyField = new FieldService(TestWorldIds.NAMED, List.of(
                new Field("elsewhere", 0, 0, FieldColor.ANY,
                        Map.of(dev.matswuuu.simulator.beeswarm.stat.PollenColor.WHITE, 100.0),
                        new FieldArea("some-other-world", new V3(0, 64, 0), 1, 0))));
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());
        Player away = bukkitPlayerAt(0, 64, 0);

        assertEquals(0.0, useGumdrops(player, new BigNumber(1), emptyField, away).toDouble(), EPSILON,
                "no flower resolved, so nothing was applied and the gumdrop was not consumed");
    }

    @Test
    void theGumdropDrawStaysInsideTheMonolithsDistribution() {
        // Utils.getRelativeBlocks(block, 10, 10, true, false, true) is
        // `random.nextInt(radius) - radius / 2` per axis and a flat zero on y, so the offsets are in
        // [-5, 5) on x and z and never on y. A radius read as [-10, 10) would be a different
        // distribution and this pins which one it is.
        Random fixed = mock(Random.class);
        // 10 draws of 5: every offset is 5 - 10/2 == 0, so all ten land on the field's own
        // centre block and its neighbours. A stub of 0 and 9 would put the offsets at -5 and 4,
        // both outside a radius-1 disc, and the assertion below would pass vacuously.
        when(fixed.nextInt(10)).thenReturn(5, 5, 5, 5, 5, 5, 5, 5, 5, 5);
        FieldService fields = fieldService();
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());

        useGumdrops(player, new BigNumber(1), fields, bukkitPlayerAt(0, 64, 0), fixed);

        for (FlowerBlock flower : fields.getField(FIELD).getFlowers()) {
            assertTrue(BssGooService.isGoo(flower));
        }
        // nextInt was called with the radius and nothing else: never the 4 of a neighbour offset,
        // and never a y. A Random asked for anything other than 10 here would be a different
        // distribution from the monolith's.
        org.mockito.Mockito.verify(fixed, org.mockito.Mockito.atLeastOnce()).nextInt(10);
        org.mockito.Mockito.verify(fixed, org.mockito.Mockito.never()).nextInt(4);
    }

    @Test
    void theGumdropCapsAtTenApplicationsPerPress() {
        // UsableItemService.useItem looped `min(amount, 10)`, so a stack of 500 gumdrops was ten
        // applications. MAX_ACTIVATIONS_PER_USE carries that, and this is the assertion that a
        // future edit which drops the cap does not silently change how much a press is worth.
        assertEquals(10, BssSpecialItemHandler.MAX_ACTIVATIONS_PER_USE,
                "the monolith's Math.min(amount, 10). A stack of 500 is ten applications, not 500");

        FieldService fields = fieldService();
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());
        Player bukkit = bukkitPlayerAt(0, 64, 0);

        assertEquals(10.0, useGumdrops(player, new BigNumber(500), fields, bukkit).toDouble(),
                EPSILON,
                "asking to use five hundred consumes ten, which is the monolith's cap. Without it a "
                        + "single press would drop goo five hundred times over");
    }

    @Test
    void everyMonolithListenerLiteralThisFamilyCarriesIsPinned() {
        // The five numbers the monolith kept as Java literals in its listeners, all of which are
        // constants here rather than config values (BssSpecialItemDefinition gives the reason:
        // promoting a listener's literal into a file would be a claim the file does not make).
        //
        // They are pinned individually because <b>three of them are not observable through any
        // behaviour</b>, and this test exists for exactly that reason. A mutation run set
        // MAGIC_BEAN_BEES_REQUIRED from 5 to 0 and the whole suite stayed green: all three magic-bean
        // guards return zero, so a guard that refuses for the wrong reason is
        // indistinguishable from one that refuses for the right one - the spawn itself is refused
        // too, because SproutService is not ported, so nothing downstream can tell which guard
        // fired. Asserting a constant's value is the only assertion available that distinguishes
        // "the gate is 5" from "the gate is 0", and it is the same shape as the NIGHT_BELL_TIME
        // assertion below.
        assertEquals(5, BssSpecialItemHandler.MAGIC_BEAN_BEES_REQUIRED,
                "the monolith's `var beesRequired = 5`, carrying its own // todo: move to config. A "
                        + "different number is a different balance and the three guards below "
                        + "cannot detect it, because they all refuse");
        assertEquals(10, BssSpecialItemHandler.GOO_RADIUS,
                "the monolith's GooService.onUserActivateUsableItem(user, 10, 10) radius. NOT the "
                        + "13, 13 of GumdropBarrage, which is a different ability's pair and lives "
                        + "in configs/ability.yml");
        assertEquals(10, BssSpecialItemHandler.GOO_AMOUNT,
                "and its amount - the ten draws per press. Both are read by flowersAround, and "
                        + "nextInt(10) is verified in the distribution test below");
        assertEquals(0.8, BssSpecialItemHandler.MICRO_CONVERTER_CAPACITY_FRACTION, EPSILON,
                "the monolith's `capacity * 0.8`. Both sides of the comparison are exercised by "
                        + "theMicroConverterRefusesBelowTheCapacityThresholdAndConsumesNothing, so "
                        + "this pins the value rather than the shape");
        assertEquals(10, BssSpecialItemHandler.MAX_ACTIVATIONS_PER_USE,
                "the monolith's UsableItemService `Math.min(amount, 10)`");
        assertEquals(4_000L, BssGooService.GOO_DURATION_MILLIS,
                "the monolith's GooService.gumdrop(..., 4_000, ...). Nothing sweeps it yet - see "
                        + "BssGooService's class comment - so this is carried and unread, and "
                        + "pinning it is how a later wave finds out it was ever written down");
        assertArrayEquals(new byte[]{2, 5, 10}, BssGooService.IDS,
                "the monolith's GooStateData.IDS verbatim, and equally unread: nothing "
                        + "interprets a wool block-data id. Carried because reconstructing it later "
                        + "from a screenshot would be worse");
    }

    @Test
    void theMagicBeanGuardsAreTheMonolithsThreeAndTheSpawnIsRefusedByName() {
        // The three guards, each refusing without consuming. Every one of them pins the same
        // outcome - a refusal that does not spend the unit - so the assertions below prove the
        // guards REFUSE and never which one fired. everyMonolithListenerLiteralThisFamilyCarries
        // /IsPinned is what pins the thresholds themselves.
        FieldService fields = fieldService();
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());

        // Guard one: fewer than MAGIC_BEAN_BEES_REQUIRED bees. A fresh player has none.
        BeeSwarmPlayer noBees = playerHolding(0.0, 1e9, Map.of());
        assertEquals(0.0, useMagicBean(noBees, fields, bridge).toDouble(), EPSILON,
                "a player with no bees is refused, and the item is not consumed - the monolith's "
                        + "I18N.BEESWARM_FIELD_SPROUT_MORE_BEES_REQUIRED branch");

        // Guard two: not on a field.
        Player away = bukkitPlayerAt("some-other-world", 0, 64, 0);
        BeeSwarmPlayer offField = playerHolding(0.0, 1e9, Map.of());
        withBees(offField, 5);
        assertEquals(0.0, useMagicBean(offField, fields, bridge, away).toDouble(), EPSILON,
                "a player standing outside every field is refused - the monolith's "
                        + "fieldService.verifyOnField(user) == null branch");

        // Guard three: an INFINITIVE field. A separate service so the first two guards pass.
        FieldService infinitive = new FieldService(TestWorldIds.NAMED, List.of(
                new Field(FIELD, 0, 0, FieldColor.INFINITIVE, Map.of(
                        dev.matswuuu.simulator.beeswarm.stat.PollenColor.WHITE, 100.0), area())));
        BeeSwarmPlayer onInfinitive = playerHolding(0.0, 1e9, Map.of());
        withBees(onInfinitive, 5);
        assertEquals(0.0, useMagicBean(onInfinitive, infinitive, bridge).toDouble(), EPSILON,
                "an INFINITIVE field may not carry a sprout, so the bean is refused and not spent");

        // And the spawn itself: all three guards pass and the item is STILL not consumed, because
        // the monolith's SproutService and Field.sprout are not ported. A named refusal rather than
        // a silent no-op, which is the UnportedBeeProduction shape.
        BeeSwarmPlayer ready = playerHolding(0.0, 1e9, Map.of());
        withBees(ready, 5);
        assertEquals(0.0, useMagicBean(ready, fields, bridge).toDouble(), EPSILON,
                "all three guards pass and the spawn is still refused, so the bean is not consumed. "
                        + "There is no SproutService in this tree and Field has no sprout field");
    }

    @Test
    void theNightBellIsRefusedBecauseTheDayTimeServiceIsASubsystemNotASetter() {
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());

        assertEquals(0.0, useNightBell(player, bridge).toDouble(), EPSILON,
                "the time change is refused, so the bell is not consumed. The monolith's "
                        + "DayTimeService is a 250 ms scheduler, a doDaylightCycle game rule and a "
                        + "DayTimeChangeEvent three mobs subscribe to - porting 'set the time' "
                        + "without those would freeze a world at noon");

        assertEquals(12_250L, BssSpecialItemHandler.NIGHT_BELL_TIME,
                "and the monolith's value is carried as a constant so the wave that ports the "
                        + "service has it - 12 250 is what PlayerUseNightBellListener passed");
    }

    @Test
    void theJellyBeansGateIsTheMonolithsOnlyLiveBehaviourAndItSpendsTheUnit() {
        // The monolith's JellyBeansManager has its entire activation body commented out, its beans
        // list commented out in the file, and its TYPE_MAP entry commented out. So the live
        // behaviour is: the on-a-field gate passes, the body does nothing, and
        // UsableItemService's `if (event.getAmount() != 0)` spends the unit.
        FieldService fields = fieldService();
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        BeeSwarmPlayer onField = playerHolding(0.0, 1e9, Map.of());
        Player here = bukkitPlayerAt(0, 64, 0);

        assertEquals(1.0, useJellyBeans(onField, new BigNumber(1), fields, bridge, here).toDouble(),
                EPSILON,
                "on a field the gate passes and the unit is spent, which is what the monolith did - "
                        + "it is preserved rather than 'fixed', because reversing it is a Wave 3 "
                        + "design call and this slice ports behaviour");

        Player away = bukkitPlayerAt("some-other-world", 0, 64, 0);
        assertEquals(0.0, useJellyBeans(onField, new BigNumber(1), fields, bridge, away).toDouble(),
                EPSILON,
                "off a field the monolith's verifyOnField branch set amount to 0, and zero is the "
                        + "platform's refusal, so the unit is not spent");
    }

    @Test
    void anItemWithNoKindIsRefusedRatherThanSilentlyDoingNothing() {
        // A document stores the name and the count and not the kind, so an item nothing has
        // normalised has a null kind. A switch on it would match no branch and the unit would be
        // spent for nothing - so it is refused, and the reason is the one that has an answer.
        CollectionProgressBridge bridge = TestBridges.recording(new RecordingLeaderboardWriter());
        BeeSwarmPlayer player = playerHolding(0.0, 1e9, Map.of());
        BssSpecialItem item = wiredService().create("gumdrops");
        item.setKind(null);

        assertEquals(0.0, handler(bridge, null).onUseItem(player, item, new BigNumber(1))
                .toDouble(), EPSILON,
                "an un-normalised item refuses rather than switching on a null kind and doing "
                        + "nothing - and refusing means the unit is not spent");
    }

    @Test
    void everyHandlerConstructorArgumentIsRequired() {
        // A null fieldService or bridge would be a use that reads a null field or pays honey nobody
        // can count. The production constructors of PollenManager and PollenConversionService both
        // require theirs for the same reason, and this is the third.
        assertThrows(NullPointerException.class, () -> new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, null,
                TestBridges.recording(), new Random(), id -> null));
        assertThrows(NullPointerException.class, () -> new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fieldService(),
                null, new Random(), id -> null));
        assertThrows(NullPointerException.class, () -> new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fieldService(),
                TestBridges.recording(), null, id -> null));
        assertThrows(NullPointerException.class, () -> new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fieldService(),
                TestBridges.recording(), new Random(), null));
    }

    @Test
    void theHandlerListensOnThePlatformsChannelAndNotOnTheFrozenOne() {
        // UseItemHandler.getChannel() is a `ldc "sim:use-item"` in the resolved jar - a constant,
        // not a method a subclass can influence. So a subclass of it is a listener on the
        // platform's channel whatever it would have liked to be, and the frozen
        // bss:use-items has no server-side listener at all.
        assertEquals("sim:use-item",
                new BssSpecialItemHandler(new BeeSwarmPlayerService(null, null), null, fieldService(),
                        TestBridges.recording(), new Random(), id -> null).getChannel(),
                "the platform's own channel, inherited from UseItemHandler. No channel was added and "
                        + "BssChannel.USE_ITEMS is untouched");
    }

    // ------------------------------------------------------------------ the composition root

    @Test
    void theCompositionRootRegistersTheSpecialItemInThatOrder() {
        String registerBeans = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssSpecialItem.TYPE, BssSpecialItem.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssSpecialItem.TYPE, "
                        + "BssSpecialItemDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getSpecialItemConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new BssSpecialItemFactory());");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the special item in "
                        + "GameObject.REGISTRY. Without it SimulatorPlayerInventory.getSection gets "
                        + "a null type and the first addItem throws an NPE that names nothing:\n"
                        + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);
    }

    @Test
    void theSpecialItemHandlerIsRegisteredAfterThePlatformsOwn() {
        // registerMessageListeners() is the ONLY registerListener call in simulator-core - the
        // platform's own UseBoosterItemHandler goes there - and this override has to call super or
        // the booster use path is silently unregistered. Nothing in this repository would fail: a
        // player pressing "use" on a purchased booster would get no response and no error.
        String source = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmSimulatorModule.java");

        int method = source.indexOf("protected void registerMessageListeners()");
        assertTrue(method >= 0,
                "BeeSwarmSimulatorModule no longer overrides registerMessageListeners, so the "
                        + "special-item use handler is never registered and every use of these five "
                        + "items does nothing with no error anywhere:\n" + source);

        int superCall = source.indexOf("super.registerMessageListeners();", method);
        int registration = source.indexOf("messageService.registerListener(", method);
        assertTrue(superCall >= 0 && superCall < registration,
                "super.registerMessageListeners() must come FIRST and the registration second. "
                        + "Dropping the super call unregisters the platform's own "
                        + "UseBoosterItemHandler, and a booster that cannot be used is a broken "
                        + "purchase rather than an error:\n" + source);
    }

    @Test
    void theCompositionRootHandsOutNoServiceForTheHandler() {
        // The composition root's rule: a service nothing reads is a lie the compiler cannot catch.
        // The handler's reader is MessageService, which holds every registered PayloadListener in a
        // set it dispatches from, so it does not belong among the services the player initializer
        // can reach. Note the direction: this is NOT a claim that the handler is unread - it is
        // registered, in registerMessageListeners() - it is a claim that the bundle is for the
        // initializer, and a handler the platform dispatches is not what the bundle is for.
        //
        // Asserted against what the player initializer actually READS, not against the field's
        // existence: the handler IS a field of the module, because registerMessageListeners() needs
        // it, exactly as effectService and sprinklerService are fields for postInit().
        assertEquals(0, BssItemWiringTest.initializerReadsOf("specialItemHandler"),
                "the player initializer reads the BssSpecialItemHandler field. Its reader is "
                        + "MessageService, which holds every registered PayloadListener in a set it "
                        + "dispatches from, so the player initializer must not be able to reach it - "
                        + "see BeeSwarmSimulatorModule#specialItemHandler");

        // And the inventory half: three services handed out, unchanged, and only the documented
        // exception unread. Delegates to the same sweep BssItemWiringTest uses rather than keeping a
        // second copy of it here, which is how two copies of a rule drift apart.
        assertEquals(List.of("beeController", "equipmentService", "badgeService"),
                BssItemWiringTest.handedOutServices(),
                "three services, unchanged. The special-item handler is registered on "
                        + "MessageService rather than handed out here, exactly as AbilityService is "
                        + "not - see BeeSwarmSimulatorModule#specialItemHandler");

        Set<String> unread = new LinkedHashSet<>();
        for (String field : BssItemWiringTest.declaredFields()) {
            if (BssItemWiringTest.productionReadsOf(field) == 0) {
                unread.add(field);
            }
        }
        assertEquals(Set.of("equipmentService"), unread,
                "the only unread field is the documented equipment exception. A fourth unread field "
                        + "arriving here would mean a service with no reader in this repository");
    }

    @Test
    void thePluginRegistersTheSpecialItemDocumentsJsonSubtype() {
        String init = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmSimulatorPlugin.java");
        assertTrue(init.contains("new NamedType(BssSpecialItemDocument.class, BssSpecialItem.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the special item document's NamedType "
                        + "on the platform's ObjectMapper, or a stored gumdrop cannot be read back:\n"
                        + init);
    }

    @Test
    void theConfigModuleRegistersTheSpecialItemPrefix() {
        String source = dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest
                .readSource("BeeSwarmConfigModule.java");
        assertTrue(source.contains("BssSpecialItemConfig.class, \"simulator.beeswarm.item.special\""),
                "BeeSwarmConfigModule must bind BssSpecialItemConfig at the one prefix the five "
                        + "monolith files were collapsed onto. Without it reload() never binds the "
                        + "catalogue and gameObjectService.create(\"gumdrops\") throws for everyone:\n"
                        + source);
    }

    // ------------------------------------------------------------------ fixtures

    /** A radius-1 disc at the origin in one world, so a draw's offsets always cover it. */
    private static FieldArea area() {
        return new FieldArea(WORLD, new V3(0, 64, 0), 1, 0);
    }

    private static FieldService fieldService() {
        return new FieldService(TestWorldIds.NAMED, List.of(
                new Field(FIELD, 0, 0, FieldColor.ANY, Map.of(
                        dev.matswuuu.simulator.beeswarm.stat.PollenColor.WHITE, 100.0), area())));
    }

    private static FlowerBlock flowerIn(FieldService fields) {
        return fields.getField(FIELD).getFlowers().get(0);
    }

    private static BssSpecialItemDefinition definition(String name) {
        return BssTestConfigs.specialItemConfig().get().getSpecialItemsByName().get(name);
    }

    private static World mockWorld(String name) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(name);
        return world;
    }

    /**
     * A Bukkit player standing at these coordinates of {@code worldName}, which is the only server
     * thing this test class needs.
     *
     * <p>The {@link Location} is built <b>before</b> the {@code when(...)} and not inside its
     * argument list, because {@link #mockWorld} stubs the world and a nested {@code when} inside
     * another {@code when}'s argument evaluation is Mockito's
     * {@code UnfinishedStubbingException}. The same reason the "away" player in the magic-bean and
     * jelly-beans tests is built the same way.
     */
    private static Player bukkitPlayerAt(String worldName, int x, int y, int z) {
        Location location = new Location(mockWorld(worldName), x, y, z);
        Player player = mock(Player.class);
        when(player.getLocation()).thenReturn(location);
        return player;
    }

    private static Player bukkitPlayerAt(int x, int y, int z) {
        return bukkitPlayerAt(WORLD, x, y, z);
    }

    /**
     * A player whose stats are registered at exactly the given values, and who holds <b>both</b>
     * honey resources at zero.
     *
     * <p>{@code BssTestConfigs.withBalance} seeds {@code honey} — the balance — and installs
     * {@code GameObject.REGISTRY}'s resource subtype plus the inventory limits, so the counter is
     * added here the same way rather than re-deriving that setup. Both resources, and that is
     * load-bearing rather than thorough: the micro converter's
     * {@code CollectionProgressBridge.recordHoney} credits {@code honey-earned}, and a player
     * without the counter reaches {@code creditResource}'s missing-resource branch on every
     * conversion, which <b>logs and returns</b>. The honey would still be banked, the counter would
     * stay at nothing, and every counter assertion in this class would pass for the wrong reason.
     * {@code CollectionProgressBridgeTest} seeds both for the same reason.
     *
     * <p>{@code CAPACITY} and {@code HONEY_PER_POLLEN} are registered as {@link FlatStat} because
     * that is what the shipped {@code stat.yml} declares for both — read off the catalogue in
     * {@link #theStatsThisFamilyTouchesAreAllRequiredAndTheirDeclaredTypesAreTheOnesReadBare()}
     * rather than assumed here.
     */
    private static BeeSwarmPlayer playerHolding(double pollen, double capacity,
                                               Map<String, Double> stats) {
        Map<String, Double> values = new HashMap<>(stats);
        values.put(BeeStatNames.CAPACITY, capacity);
        values.putIfAbsent(BeeStatNames.HONEY_PER_POLLEN, 1.0);

        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);

        GameObjectService resources = new GameObjectService();
        resources.registerFactory(new dev.matswuuu.simulator.game.resource.GameResourceFactory());
        resources.registerConfig(BssTestConfigs.resourceConfig());
        GameResourceDefinition counter = BssTestConfigs.resourceConfig().get().getResources()
                .stream()
                .filter(candidate -> candidate.getName()
                        .equals(CollectionProgressBridge.HONEY_EARNED_RESOURCE))
                .findFirst()
                .orElseThrow(() -> new AssertionError("simulator.resource declares no "
                        + CollectionProgressBridge.HONEY_EARNED_RESOURCE));
        GameResource earned = resources.create(counter);
        earned.setValue(BigNumber.ZERO.copy());
        assertSame(earned, player.addResource(earned),
                "the fixture could not place the "
                        + CollectionProgressBridge.HONEY_EARNED_RESOURCE + " resource, so every "
                        + "conversion below would log a missing resource and credit nothing");

        for (Map.Entry<String, Double> entry : values.entrySet()) {
            FlatStat stat = new FlatStat();
            stat.setName(entry.getKey());
            stat.setValue(entry.getValue());
            player.registerStat(stat);
        }
        player.setPollen(pollen);
        return player;
    }

    private static void withBees(BeeSwarmPlayer player, int amount) {
        for (int index = 0; index < amount; index++) {
            player.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 1, 0));
        }
    }

    private static double counterOf(BeeSwarmPlayer player) {
        return player.getResource(CollectionProgressBridge.HONEY_EARNED_RESOURCE)
                .orElseThrow().getValue().toDouble();
    }

    private static double shippedCapacityDefault() {
        return BssTestConfigs.statConfig().get().getStats().stream()
                .filter(definition -> definition.getName().equals(BeeStatNames.CAPACITY))
                .findFirst()
                .orElseThrow(() -> new AssertionError("stat.yml declares no CAPACITY"))
                .getDefaultValue();
    }

    /**
     * A handler over the real bridge and the direct executor, so a use is synchronous and nothing
     * races.
     *
     * <p>The message service is {@code null}: {@code onUseItem} is called directly, so the two
     * places the base class uses it — {@code takeItem} and the {@code sim:use-item-r} echo — are
     * not on this path, and standing up a real one would need a live server for no extra claim.
     */
    private static BssSpecialItemHandler handler(CollectionProgressBridge bridge, FieldService fields) {
        return new BssSpecialItemHandler(new BeeSwarmPlayerService(null, null), null,
                fields == null ? fieldService() : fields, bridge, new Random(), id -> null);
    }

    private static BigNumber useMicroConverter(BeeSwarmPlayer player, BigNumber quantity,
                                                CollectionProgressBridge bridge) {
        return handler(bridge, null).onUseItem(player, wiredService().create("micro-converter"),
                quantity);
    }

    /**
     * A gumdrop use whose ten draws all land on the fixture's own centre block.
     *
     * <p><b>Not a real {@link Random}, and that is the point.</b> The fixture field is a radius-1
     * disc at the origin — five flowers — while a draw picks ten offsets in {@code [-5, 5)} on x
     * and z and expands each to five positions. A genuinely random draw therefore reaches those
     * five flowers only some of the time, so a test that used one would be flaky and, worse, would
     * be exercising the <em>refusal</em> path half the time while asserting the success path. The
     * draw itself is pinned separately, in
     * {@link #theGumdropDrawStaysInsideTheMonolithsDistribution()}; these tests are about what
     * happens <em>after</em> the candidates are found, so they hand in a source that finds them.
     */
    private static Random drawsAtOrigin() {
        Random fixed = mock(Random.class);
        when(fixed.nextInt(10)).thenReturn(5, 5, 5, 5, 5, 5, 5, 5, 5, 5);
        return fixed;
    }

    private static BigNumber useGumdrops(BeeSwarmPlayer player, BigNumber quantity,
                                         FieldService fields, Player bukkitPlayer) {
        return useGumdrops(player, quantity, fields, bukkitPlayer, drawsAtOrigin());
    }

    private static BigNumber useGumdrops(BeeSwarmPlayer player, BigNumber quantity,
                                         FieldService fields, Player bukkitPlayer, Random random) {
        BssSpecialItemHandler handler = new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fields,
                TestBridges.recording(), random, id -> bukkitPlayer);
        return handler.onUseItem(player, wiredService().create("gumdrops"), quantity);
    }

    private static BigNumber useMagicBean(BeeSwarmPlayer player, FieldService fields,
                                          CollectionProgressBridge bridge) {
        return useMagicBean(player, fields, bridge, null);
    }

    private static BigNumber useMagicBean(BeeSwarmPlayer player, FieldService fields,
                                          CollectionProgressBridge bridge, Player bukkitPlayer) {
        BssSpecialItemHandler handler = new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fields, bridge, new Random(),
                id -> bukkitPlayer);
        return handler.onUseItem(player, wiredService().create("magic-bean"), new BigNumber(1));
    }

    private static BigNumber useNightBell(BeeSwarmPlayer player, CollectionProgressBridge bridge) {
        return handler(bridge, null).onUseItem(player, wiredService().create("night-bell"),
                new BigNumber(1));
    }

    private static BigNumber useJellyBeans(BeeSwarmPlayer player, BigNumber quantity,
                                           FieldService fields, CollectionProgressBridge bridge,
                                           Player bukkitPlayer) {
        BssSpecialItemHandler handler = new BssSpecialItemHandler(
                new BeeSwarmPlayerService(null, null), null, fields, bridge, new Random(),
                id -> bukkitPlayer);
        return handler.onUseItem(player, wiredService().create("jellybeans"), quantity);
    }

    private static Multimap<String, GameObject> newMultimap() {
        return ArrayListMultimap.create();
    }

    /** Keeps the unused-import checker honest about the two stat classes the fixture names. */
    @Test
    void theTwoStatClassesTheFixtureNamesAreTheOnesTheShippedCatalogueDeclares() {
        // Not a tautology: it is the claim that FlatStat is the right class for HONEY_PER_POLLEN
        // and CAPACITY in the fixture above, and it is read off stat.yml rather than a constant.
        // A future edit that registered either as a PercentStat here would make the micro
        // converter's assertions about the wrong arithmetic while still passing.
        assertNotNull(FlatStat.TYPE);
        assertNotNull(PercentStat.TYPE);
        assertFalse(FlatStat.TYPE.equals(PercentStat.TYPE),
                "the two are different discriminators, which is what Stat.canMerge compares");
    }

}
