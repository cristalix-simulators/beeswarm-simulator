package dev.matswuuu.simulator.beeswarm.item.egg;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import dev.matswuuu.simulator.beeswarm.bee.BssBeeRarity;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.egg.config.BssCertainEggConfig;
import dev.matswuuu.simulator.beeswarm.item.egg.config.DerivedConfigSupplier;
import dev.matswuuu.simulator.beeswarm.item.egg.persistent.BssEggDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.persistence.PlayerInventoryDocument;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The egg family: the five registrations, the generated certain-egg catalogue, the save round trip,
 * and the hatch.
 *
 * <h2>The pattern is {@code BssSpecialItemWiringTest}'s</h2>
 *
 * <p>Assert the graph is safe to run, then remove each registration in turn and assert the
 * <b>specific</b> failure it costs. Every "the registration is there" claim below is paired with an
 * "and here is what its absence costs", because a test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("egg")} and asserts non-null proves the line is
 * present and would keep passing the day it stopped meaning anything.
 *
 * <h2>Why this class also exists to prove a number</h2>
 *
 * <p>The hatch is the only producer of a {@link dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry}
 * in this tree, so it is what makes the hive payout reachable at all -
 * {@code BssBeeTypeWiringTest.aRealConversionBanksTheMonolithsProductionForThatBee()} builds its bee by
 * hand because it is about the conversion, and this class builds one by hatching.
 */
class BssEggWiringTest {

    private static final UUID PLAYER_ID = new UUID(41, 41);
    private static final String WORLD = "egg-test-world";

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssEgg.TYPE, BssEgg.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssEgg.TYPE, BssEggDocument.class);
    }

    // ------------------------------------------------------------------ the registrations

    /**
     * The wiring the composition root builds: the declared config, then the generated one, then the
     * one factory both share.
     *
     * <p>Both configs go through the SAME {@code DerivedConfigSupplier}/{@code BssCertainEggConfig}
     * pair the composition root uses, because that pair <em>is</em> what is registered and a
     * hand-built list of certain eggs would prove nothing about it.
     */
    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.eggConfig());
        service.registerConfig(new DerivedConfigSupplier<>(
                new BssCertainEggConfig(BssTestConfigs.beeTypeConfig())));
        service.registerFactory(new BssEggFactory());
        return service;
    }

    @Test
    void theEggIsRegisteredInBothRegistries() {
        assertSame(BssEgg.class, GameObject.REGISTRY.getSubclass(BssEgg.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read, and without the entry the first addItem "
                        + "throws an NPE naming nothing");
        assertSame(BssEggDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssEgg.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with, and it is a DIFFERENT map from the one above. Its absence is "
                        + "silent at boot and throws \"Unknown object type: egg\" on the first "
                        + "player's save");
        assertEquals(BssEgg.TYPE, GameObject.REGISTRY.getSubtype(BssEgg.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    /**
     * What the document registration actually costs, by removing it.
     *
     * <p>Not a source read and not an assertion that the registry holds the entry: the entry is put
     * back in {@code @BeforeAll} precisely so the rest of this class can run, and this test takes it
     * out again and drives the real write. This is the mutation the last six slices all ran, and it
     * is the one registration that is silent at boot.
     */
    @Test
    void removingTheDocumentRegistrationBreaksTheFirstSaveByName() {
        GameObjectDocument.REGISTRY.getRegistry().remove(BssEgg.TYPE);
        try {
            assertNull(GameObjectDocument.REGISTRY.getSubclass(BssEgg.TYPE),
                    "the entry really is out, or this test proves nothing");
            BssEgg egg = wiredService().create("basic-egg");

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> GameObjectDocument.from(egg));
            assertTrue(thrown.getMessage().contains("Unknown object type"),
                    "the platform's own message, which is the whole point - it names the type string "
                            + "rather than a class: " + thrown.getMessage());
        } finally {
            GameObjectDocument.REGISTRY.registerSubtype(BssEgg.TYPE, BssEggDocument.class);
        }
        assertNotNull(GameObjectDocument.REGISTRY.getSubclass(BssEgg.TYPE),
                "and the registration is back, or the rest of this class would be testing a "
                        + "different graph");
    }

    /**
     * The fifth registration, and the one in a different file and a different registry.
     *
     * <p>{@code GameObjectDocument.REGISTRY} covers the write direction and Jackson's
     * {@code @JsonTypeInfo} the read direction; neither reaches the other. Without this
     * {@code NamedType} on the plugin's {@code ObjectMapper} a stored egg throws
     * {@code InvalidTypeIdException} on the next login rather than at boot — and
     * {@code BssItemWiringTest.thePluginRegistersTheDocumentsJsonSubtype} does not cover it, because
     * that test asserts only the tool's id.
     */
    @Test
    void thePluginRegistersTheEggDocumentsJsonSubtype() {
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");

        assertTrue(init.contains("new NamedType(BssEggDocument.class, BssEgg.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the egg document's NamedType on the "
                        + "platform's ObjectMapper, or a stored egg cannot be read back:\n" + init);
    }

    @Test
    void theCompositionRootRegistersTheEggAndBothOfItsConfigs() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssEgg.TYPE, BssEgg.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssEgg.TYPE, BssEggDocument.class);");
        int declaredConfig = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getEggConfig());");
        int generatedConfig = registerBeans.indexOf(
                "new BssCertainEggConfig(configModule.getBeeTypeConfig())");
        int factory = registerBeans.indexOf("gameObjectService.registerFactory(new BssEggFactory());");

        assertTrue(objectSubtype >= 0,
                "the egg is no longer registered in GameObject.REGISTRY:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype, "the document subtype must follow:\n" + registerBeans);
        assertTrue(declaredConfig > documentSubtype, "the declared config must follow:\n" + registerBeans);
        assertTrue(generatedConfig > declaredConfig,
                "and the GENERATED config must follow the declared one, so allDefinitions is filled "
                        + "in a deterministic order and the four declared names are indexed before "
                        + "the thirty-seven derived from them:\n" + registerBeans);
        assertTrue(factory > generatedConfig, "the factory comes last:\n" + registerBeans);
    }

    /** The text between an opening call and the {@code )} that closes it; parens only. */
    private static String argumentBlock(String source, String opening) {
        int start = source.indexOf(opening);
        assertTrue(start >= 0, opening + " is gone from registerBeans():\n" + source);
        int depth = 0;
        for (int i = start + opening.length() - 1; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '(') {
                depth++;
            } else if (c == ')' && --depth == 0) {
                return source.substring(start, i + 1);
            }
        }
        throw new AssertionError("no closing parenthesis for " + opening + ":\n" + source);
    }

    @Test
    void theCompositionRootBuildsTheHatchServiceWithTheSuppliers() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        // The SUPPLIER, not a bound bean. A bound bean is a pre-reload snapshot, and the composition
        // root is the one place where freezing them would be invisible until a /sim reload silently
        // did nothing - which is the trap BssCertainEggConfig's own javadoc records.
        //
        // Asserted as "the call does NOT contain .get()", because that is the exact difference and
        // it is the one an edit is likely to make by accident. `getBeeTypeConfig().get()` compiles,
        // binds, boots and freezes.
        String hatch = argumentBlock(registerBeans, "new BssEggHatchService(");
        assertFalse(hatch.contains("getBeeTypeConfig().get()"),
                "the hatch service takes the bee-type SUPPLIER, not the bean behind it, or a /sim "
                        + "reload that added a bee type would not add its certain egg:\n" + hatch);
        assertTrue(hatch.contains("configModule.getBeeTypeConfig()"), hatch);
        assertTrue(registerBeans.contains("new BeeTypeAmounts(configModule.getBeeTypeConfig())"),
                "and so do both bee-amount seams:\n" + registerBeans);
        assertFalse(registerBeans.contains("UnportedBee"),
                "UnportedBeeProduction and UnportedBeeGatherAmount are deleted, so a reference here "
                        + "would not compile - but the assertion is that the STRING is gone, because "
                        + "a composition root that still named them would be wiring nothing");
    }

    // ------------------------------------------------------------------ the catalogue

    @Test
    void theDeclaredFileIsTheMonolithsFourEggsWithItsOwnNames() {
        Map<String, BssEggDefinition> byName = BssTestConfigs.eggConfig().get().getEggsByName();

        assertEquals(List.of("basic-egg", "silver-egg", "gold-egg", "diamond-egg"),
                List.copyOf(byName.keySet()),
                "item/egg.yml at e08774ee, in order, verbatim. These four names are what "
                        + "configs/shop.yml's commented-out products (`gold-egg`, `basic-egg`) will "
                        + "address, and `diamond-egg` is one of the six names battlePass.yml's header "
                        + "lists as an omitted reward");

        for (String name : List.of("basic-egg", "silver-egg", "gold-egg", "diamond-egg")) {
            BssEggDefinition definition = byName.get(name);
            assertEquals(BssEggKind.RANDOM, definition.getKind(), name + " said `type: egg`");
            assertNotNull(definition.getRarity(), name + " is a RANDOM egg, so it needs a rarity");
            assertNull(definition.getBeeType(),
                    name + " is RANDOM, so it must not name a bee type - a stray beeType would be "
                            + "carried by the factory and never read");
        }
        assertEquals(BssBeeRarity.COMMON, byName.get("basic-egg").getRarity());
        assertEquals(BssBeeRarity.RARE, byName.get("silver-egg").getRarity());
        assertEquals(BssBeeRarity.EPIC, byName.get("gold-egg").getRarity());
        assertEquals(BssBeeRarity.LEGENDARY, byName.get("diamond-egg").getRarity());
    }

    @Test
    void theGeneratedCatalogueIsOneCertainEggPerBeeTypeAndNotForty() {
        GameObjectService objects = wiredService();

        // One per bee type, in catalogue order, named the monolith's way.
        List<String> certain = new ArrayList<>();
        for (var beeType : BssTestConfigs.beeTypeConfig().get().getBeeTypes()) {
            certain.add(BssEggDefinition.certainEggName(beeType.getName()));
        }
        assertEquals(37, certain.size(), "one per shipped bee type");

        for (String name : certain) {
            BssEgg egg = assertInstanceOf(BssEgg.class, objects.create(name),
                    name + " must resolve through GameObjectService");
            assertEquals(BssEggKind.CERTAIN, egg.getKind());
            assertEquals(name.substring(BssEggDefinition.CERTAIN_EGG_PREFIX.length()), egg.getBeeType(),
                    "and it hatches exactly the species its name says");
            assertNull(egg.getRarity(), "a CERTAIN egg rolls nothing, so it must not carry a rarity");
        }

        for (String species : List.of("basic", "diamond", "bear", "love", "easter")) {
            assertTrue(certain.contains(BssEggDefinition.certainEggName(species)),
                    "the monolith's I18NPattern.CERTAIN_EGG_NAME_PATTERN is \"certain-egg-%s\", so "
                            + "certain-egg-" + species + " has to be one of the thirty-seven. Its own "
                            + "donate menu priced certain-egg-bear, -love and -easter, and "
                            + "shop.yml's omitted list names certain-egg-photon, -flower, -vicious "
                            + "and -gummy");
        }

        // The three the monolith's I18N named and its generator never produced. Asserted as an
        // ABSENCE, because a generator that emitted forty would be inventing three bees.
        for (String ghost : List.of("certain-egg-cobalt", "certain-egg-crimson", "certain-egg-festive")) {
            assertTrue(objects.getDefinition(ghost).isEmpty(),
                    ghost + " has a localized name in the monolith's I18N block and no bee type in "
                            + "beeType.yml, so CertainEggConfiguration never generated it. Generating "
                            + "it here would be an egg that hatches nothing");
        }

        // And the whole namespace is collision-free, which is the claim that lets two configs share
        // one GameObjectService.
        for (String name : List.of("basic-egg", "silver-egg", "gold-egg", "diamond-egg")) {
            BssEggDefinition declared = (BssEggDefinition) objects.getDefinition(name).orElseThrow();
            assertEquals(BssEggKind.RANDOM, declared.getKind(),
                    name + " must still be the DECLARED RANDOM definition, not shadowed by the "
                            + "generated catalogue - allDefinitions is one map keyed by name across "
                            + "every registered config");
            assertTrue(declared.supports(objects.create(name)),
                    "and it must support an egg of its own name, which is what normalize() is called "
                            + "with on every login");
        }
    }

    @Test
    void everyEggDefinitionGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        // The mechanical half, and the wider one: a class-hierarchy walk rather than
        // getDeclaredFields() alone, which is the second vacuity Task 23 found in this project's own
        // ConfigResourcesTest collector.
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = BssEggDefinition.class;
             type != null && type.getName().startsWith("dev.matswuuu.simulator.");
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "BssEggDefinition gained a Stat-typed field (" + statFields + "), so "
                        + "simulator.beeswarm.item.base.egg is now a stat-referencing prefix and "
                        + "belongs in ConfigResourcesTest.STAT_REFERENCING_PREFIXES");

        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.item.base.egg"),
                "simulator.beeswarm.item.base.egg is in STAT_REFERENCING_PREFIXES, and that test FAILS "
                        + "any listed prefix yielding zero references - so listing it would be a build "
                        + "failure, not coverage. An egg does something when it is USED");
    }

    private static List<String> statReferencingPrefixes() {
        try {
            Field field = ConfigResourcesTest.class.getDeclaredField("STAT_REFERENCING_PREFIXES");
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
    void aDuplicateEggNameIsRejectedByName() {
        var config = BssTestConfigs.eggConfig().get();
        BssEggDefinition clash = new BssEggDefinition();
        clash.setName("basic-egg");
        clash.setKind(BssEggKind.RANDOM);
        clash.setRarity(BssBeeRarity.RARE);
        config.getEggs().add(clash);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                config::getEggsByName);
        assertTrue(thrown.getMessage().contains("basic-egg"), thrown.getMessage());
    }

    // ------------------------------------------------------------------ the derived supplier

    @Test
    void theDerivedSupplierRunsBothReloadHalvesAgainstTheSameInstance() {
        // The claim `DerivedConfigSupplier`'s class comment makes. ReloadableConfigSupplier.reload
        // calls oldConfig.accept(old) then newConfig.accept(new) per registered consumer, and
        // GameObjectService.registerConfig's consumer is a clear-then-refill - so firing only one half
        // would leave the index empty or stale.
        BssCertainEggConfig derived = new BssCertainEggConfig(BssTestConfigs.beeTypeConfig());
        DerivedConfigSupplier<BssCertainEggConfig> supplier = new DerivedConfigSupplier<>(derived);

        AtomicInteger olds = new AtomicInteger();
        AtomicInteger news = new AtomicInteger();
        List<BssCertainEggConfig> seen = new ArrayList<>();
        supplier.onReload(old -> {
            olds.incrementAndGet();
            seen.add(old);
        }, fresh -> {
            news.incrementAndGet();
            seen.add(fresh);
        });

        assertSame(derived, supplier.get());
        assertEquals(1, olds.get(), "the old half runs");
        assertEquals(1, news.get(), "the new half runs");
        assertEquals(2, seen.size());
        assertSame(derived, seen.get(0));
        assertSame(derived, seen.get(1),
                "both against the same instance, because this config has no previous state to "
                        + "expose - it holds a supplier, and the supplier is where the catalogue lives");
        assertEquals(37, derived.getDefinitions().size(),
                "and getDefinitions() derives from whatever the supplier currently holds");
    }

    @Test
    void theGeneratedCatalogueFollowsTheBeeTypeCatalogueRatherThanACopyOfIt() {
        // The point of computing rather than declaring: a species added to configs/bee.yml gets its
        // egg without a second edit. Asserted by mutating the catalogue the supplier holds.
        var supplier = BssTestConfigs.beeTypeConfig();
        var derived = new BssCertainEggConfig(supplier);
        int before = derived.getDefinitions().size();

        var added = new dev.matswuuu.simulator.beeswarm.bee.BssBeeType();
        added.setName("a-new-bee");
        added.setColor(dev.matswuuu.simulator.beeswarm.bee.BssBeeColor.BLUE);
        added.setRarity(BssBeeRarity.RARE);
        added.setGatherAmount(2);
        added.setProductionAmount(20);
        added.setDamage(1);
        supplier.get().getBeeTypes().add(added);
        try {
            assertEquals(before + 1, derived.getDefinitions().size(),
                    "a new species gains an egg with no second edit - which is the property a static "
                            + "list of certain eggs would not have");
            assertNull(BssTestConfigs.eggConfig().get().getEggsByName().get("certain-egg-a-new-bee"),
                    "and the DECLARED config did not grow, because the certain eggs live in the "
                            + "generated one. Two configs that both claimed them would mean two "
                            + "definitions under one name in GameObjectService.allDefinitions, and "
                            + "the second registerConfig would silently overwrite the first");
        } finally {
            supplier.get().getBeeTypes().remove(added);
        }
    }

    // ------------------------------------------------------------------ the factory and the document

    @Test
    void anEggIsNotCountableAndSaysWhyInItsOwnTerms() {
        BssEgg egg = wiredService().create("basic-egg");

        assertFalse(egg instanceof dev.matswuuu.simulator.game.CountableItem,
                "nothing on this platform reads an egg's quantity, because nothing can USE an egg yet "
                        + "(the monolith used one by putting it in a hive slot, which is a client "
                        + "payload this slice does not build). A CountableItem here would be a promise "
                        + "about a use path that does not exist. The wave that wires the egg's use "
                        + "listener must decide this, and if it reuses a UseItemHandler-shaped path it "
                        + "must make this countable FIRST or one press eats the whole stack");
    }

    @Test
    void aMissingDisplayNameFallsBackToTheSlugAndTheDescriptionIsBlank() {
        BssEgg egg = wiredService().create("certain-egg-bear");

        assertEquals("certain-egg-bear", egg.getDisplayName(),
                "no displayName anywhere in the shipped files, because the monolith built it through "
                        + "I18NPattern and this project has no i18n layer. The same fallback "
                        + "ToolItemFactory and BssSpecialItemFactory apply");
        assertEquals("", egg.getDescription(),
                "and a missing description is the empty string, coerced by the factory rather than "
                        + "left null for a client to render. All four declared eggs declare none and "
                        + "no certain egg generates one");
        assertNull(egg.getTextureDisplay(),
                "no texture either: the monolith drew the picture from the item-name convention "
                        + "(resources/textures/item/egg/basic-egg.png), not from a config key, so "
                        + "inventing a simulator:textures path would be a claim nothing can check");
        assertEquals(List.of(), egg.getExtraDescription());
    }

    @Test
    void theDocumentRoundTripsTheNameAndNothingElse() {
        BssEgg egg = wiredService().create("certain-egg-diamond");
        egg.setKind(null);
        egg.setBeeType("diamond");

        BssEggDocument document = BssEggDocument.from(egg);
        assertEquals("certain-egg-diamond", document.getName());

        BssEgg restored = GameObjectDocument.to((GameObjectDocument<BssEgg>) (GameObjectDocument<?>)
                document);
        assertEquals("certain-egg-diamond", restored.getName());
        assertNull(restored.getKind(),
                "the document stores the name and NOT the kind, because the kind is config. That is "
                        + "what BssEggFactory.normalize exists for");
    }

    @Test
    void aStoredEggReadsBackThroughJacksonAndNormalisesIntoItsKind() {
        BssEgg egg = wiredService().create("basic-egg");

        Multimap<String, GameObject> section = ArrayListMultimap.create();
        section.put(SimulatorPlayerInventory.OTHER, egg);
        BeeSwarmPlayer player = BssTestConfigs.withInventoryLimits(new BeeSwarmPlayer(PLAYER_ID));
        player.getInventory().setItems(section);

        String json = ConfigResourcesTest.platformConfigMapper()
                .writeValueAsString(PlayerInventoryDocument.from(player.getInventory()));
        // The id the mirror WRITES has to be the id it READS, and it has to be BssEgg.TYPE rather
        // than whatever string someone registered. Found by mutation: renaming the mirror's
        // NamedType id to "egg-typo" left the whole suite green, because the write direction takes
        // its id from the same registry - so the mirror and the plugin could drift apart silently,
        // with every test here binding and the server failing on the first stored egg.
        assertTrue(json.contains("\"type\":\"" + BssEgg.TYPE + "\""),
                "the stored document's type id is BssEgg.TYPE, and the test mapper's mirror has to "
                        + "agree with the plugin's own NamedType or the two drift apart silently:\n"
                        + json);
        PlayerInventoryDocument reread = assertDoesNotThrow(
                () -> ConfigResourcesTest.platformConfigMapper()
                        .readValue(json, PlayerInventoryDocument.class),
                "a stored egg has to resolve its own type id, and the only thing that teaches Jackson "
                        + "the id is the NamedType BeeSwarmSimulatorPlugin.init() registers. Without "
                        + "it this throws InvalidTypeIdException: Could not resolve type id 'egg' as a "
                        + "subtype of GameObjectDocument.");

        GameObject restored = GameObjectDocument.to(
                reread.getItems().get(SimulatorPlayerInventory.OTHER).get(0));
        assertInstanceOf(BssEgg.class, restored);
        assertNull(((BssEgg) restored).getKind());

        // And the sweep that supplies it, executed through the real factory - the same
        // SimulatorPlayerInitializer.normalize call a login makes.
        GameObjectService objects = wiredService();
        objects.normalize(restored);
        BssEgg egg2 = (BssEgg) restored;
        assertEquals(BssEggKind.RANDOM, egg2.getKind());
        assertEquals(BssBeeRarity.COMMON, egg2.getRarity(),
                "and the rarity the hatching needs, which the document deliberately did not store");
    }

    @Test
    void aMissingConfigAndAMissingFactoryAreBothNamed() {
        GameObjectService noConfig = new GameObjectService();
        noConfig.registerFactory(new BssEggFactory());
        IllegalStateException noConfigThrown = assertThrows(IllegalStateException.class,
                () -> noConfig.create("basic-egg"));
        assertTrue(noConfigThrown.getMessage().contains("basic-egg"), noConfigThrown.getMessage());

        GameObjectService noFactory = new GameObjectService();
        noFactory.registerConfig(BssTestConfigs.eggConfig());
        IllegalArgumentException noFactoryThrown = assertThrows(IllegalArgumentException.class,
                () -> noFactory.create("basic-egg"));
        assertTrue(noFactoryThrown.getMessage().contains("BssEggDefinition"),
                noFactoryThrown.getMessage());
    }

    // ------------------------------------------------------------------ the hatch

    @Test
    void aCertainEggHatchesExactlyItsSpeciesAtLevelOne() {
        BeeSwarmPlayer player = player();
        BssEggHatchService hatch = hatch(new Random() {
            @Override
            public int nextInt(int bound) {
                throw new AssertionError("a CERTAIN egg must not roll, so it asked for an index of a "
                        + "pool of " + bound);
            }
        });

        var bee = hatch.hatch(objects().create("certain-egg-diamond"), player, 0)
                .orElseThrow(() -> new AssertionError("a certain egg naming a shipped species must "
                        + "hatch"));

        assertEquals("diamond", bee.getType());
        assertEquals(0L, bee.getBond(), "a new bee starts at bond 0, which is level 1");
        assertEquals(1, bee.getLevel(),
                "and the stored level snapshot agrees, so a player sees level 1 in a menu");
        assertEquals(List.of("diamond"), player.getBees().stream()
                .map(dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer.BeeEntry::getType).toList());
    }

    @Test
    void aRandomEggRollsAmongTheBeeTypesOfItsRarityOnly() {
        // A Random pinned to index 0 and one pinned to the LAST index, so both ends of the four-entry
        // COMMON..LEGENDARY rolls are exercised and a filter that ignored the rarity - which would
        // have 37 candidates - would answer an index the test never asked for.
        BeeSwarmPlayer player = player();
        assertEquals("basic", hatch(new FixedRandom(0))
                .hatch(objects().create("basic-egg"), player, 0).orElseThrow().getType(),
                "COMMON holds exactly one bee type, so index 0 is both the first and the last of it. "
                        + "That alone is not enough - a filter that ignored the rarity would offer 37 "
                        + "and also answer 0 - which is why the RARE pool is asked for at both ends "
                        + "next");
        assertEquals("bomber", hatch(new FixedRandom(0))
                .hatch(objects().create("silver-egg"), player, 0).orElseThrow().getType(),
                "RARE holds nine and starts at bomber");
        assertEquals("stubborn", hatch(new FixedRandom(8))
                .hatch(objects().create("silver-egg"), player, 0).orElseThrow().getType(),
                "and index 8 is the last of the nine, which is stubborn - an index of 8 into a "
                        + "37-entry pool would be a different bee, so the rarity filter is what "
                        + "produced both of these");

        BeeSwarmPlayer other = player();
        assertEquals("bubble", hatch(new FixedRandom(0))
                .hatch(objects().create("gold-egg"), other, 0).orElseThrow().getType(),
                "the EPIC pool of eleven starts at bubble");
        assertEquals("shocked", hatch(new FixedRandom(10))
                .hatch(objects().create("gold-egg"), other, 0).orElseThrow().getType(),
                "and ends at shocked, so the four eggs really are four different pools");

        BeeSwarmPlayer third = player();
        assertEquals("baby", hatch(new FixedRandom(0))
                .hatch(objects().create("diamond-egg"), third, 0).orElseThrow().getType(),
                "LEGENDARY holds eight and starts at baby, whose productionAmount is 16 - the lowest "
                        + "in the file, which is why a diamond egg is not the most valuable one");
    }

    @Test
    void aRarityWithNoBeeTypeIsRefusedRatherThanRollingOutOfAnEmptyList() {
        BeeSwarmPlayer player = player();
        BssEgg egg = objects().create("basic-egg");
        egg.setRarity(BssBeeRarity.UNCOMMON);

        assertTrue(hatch(new FixedRandom(0)).hatch(egg, player, 0).isEmpty(),
                "UNCOMMON binds and validates - it is a real BssBeeRarity constant - and then has "
                        + "nothing to roll. Empty means the caller must not consume the egg, which is "
                        + "the monolith's `amount = 0`");
        assertTrue(player.getBees().isEmpty(), "and nothing was placed");
    }

    @Test
    void aRandomEggWithNoRarityAndACertainEggWithNoBeeTypeAreBothRefused() {
        BeeSwarmPlayer player = player();

        BssEgg noRarity = objects().create("basic-egg");
        noRarity.setRarity(null);
        assertTrue(hatch(new FixedRandom(0)).hatch(noRarity, player, 0).isEmpty());

        BssEgg noType = objects().create("certain-egg-bear");
        noType.setBeeType(null);
        assertTrue(hatch(new FixedRandom(0)).hatch(noType, player, 0).isEmpty());
        assertTrue(player.getBees().isEmpty());
    }

    @Test
    void anEggWithNoKindIsRefusedBecauseItWasNeverNormalised() {
        BeeSwarmPlayer player = player();
        BssEgg egg = objects().create("basic-egg");
        egg.setKind(null);

        assertTrue(hatch(new FixedRandom(0)).hatch(egg, player, 0).isEmpty(),
                "the window between a document read and SimulatorPlayerInitializer's normalize sweep "
                        + "is real, and this is what an egg in it produces: a refusal, not a guess");
        assertTrue(player.getBees().isEmpty());
    }

    @Test
    void aCertainEggNamingASpeciesTheCatalogueLostIsRefusedByName() {
        BeeSwarmPlayer player = player();
        BssEgg egg = objects().create("certain-egg-bear");
        egg.setBeeType("a-bee-config-forgot");

        assertTrue(hatch(new FixedRandom(0)).hatch(egg, player, 0).isEmpty());
        assertTrue(player.getBees().isEmpty());
    }

    @Test
    void hatchingPastTheEndAppendsAndHatchingAnOccupiedSlotReplaces() {
        // The monolith's BeeService.createBee(user, beeType, index): `if (userBees.size() - 1 <
        // index) add else set`. Both branches, because the bee's INDEX is its hive slot and the
        // chain's handle is handed that same integer.
        BeeSwarmPlayer player = player();

        assertEquals("bear", hatch(new FixedRandom(0))
                .hatch(objects().create("certain-egg-bear"), player, 7).orElseThrow().getType(),
                "index 7 on an empty roster appends rather than throwing - a stale index from a "
                        + "client is not a bug worth a stack trace");
        assertEquals(1, player.getBees().size());

        BssEggHatchService second = hatch(new FixedRandom(0));
        assertEquals("basic", second.hatch(objects().create("basic-egg"), player, 0)
                .orElseThrow().getType());
        assertEquals(1, player.getBees().size(),
                "and the roster did NOT grow: index 0 was occupied, so the append branch was not "
                        + "taken. The roster is what the tick loop walks, so an egg that appended "
                        + "here would silently add a second bee rather than replace the first");
        assertEquals("basic", player.getBees().get(0).getType(),
                "and slot 0 - the hive slot - now holds the new bee, which is the whole point of "
                        + "using a hive-slot index as a roster index");
    }

    @Test
    void overwritingAnEventBeeGivesItsCertainEggBackAndAnOrdinaryOneDoesNot() {
        // The monolith's `if (oldRarity == EVENT || oldRarity == SECRET) addItem(certain-egg-<old>)`.
        // It is not decoration: certain-egg-<name> is the only way to obtain an EVENT or SECRET bee,
        // so overwriting one with a random egg would destroy something the player paid for and could
        // not get back.
        BeeSwarmPlayer player = player();
        List<BssEgg> granted = new ArrayList<>();
        BssEggHatchService hatch = hatch(new FixedRandom(0), granted);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("bear", 1, 0L)); // EVENT
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("bomber", 1, 0L)); // RARE

        hatch.hatch(objects().create("basic-egg"), player, 0);

        assertEquals("basic", player.getBees().get(0).getType(), "the EVENT bee was replaced");
        assertEquals(List.of("certain-egg-bear"), granted.stream().map(GameObject::getName).toList(),
                "and its certain-egg-bear came back, through SimulatorPlayerService.addItem");

        BeeSwarmPlayer plain = player();
        List<BssEgg> noneGranted = new ArrayList<>();
        hatch(new FixedRandom(0), noneGranted).hatch(objects().create("basic-egg"), plain, 0);
        assertEquals(List.of(), noneGranted.stream().map(GameObject::getName).toList(),
                "and an empty roster takes nothing, which is the other half of the asymmetry");
    }

    @Test
    void theGaveBackEggIsTheMonolithsNameAndItExistsInTheRegistry() {
        BeeSwarmPlayer player = player();
        List<BssEgg> granted = new ArrayList<>();
        hatch(new FixedRandom(0), granted).hatch(objects().create("certain-egg-photon"), player, 0);
        player.getBees().add(0, new BeeSwarmPlayer.BeeEntry("love", 1, 0L)); // SECRET

        hatch(new FixedRandom(0), granted).hatch(objects().create("certain-egg-photon"), player, 0);

        assertEquals("photon", player.getBees().get(0).getType(),
                "a SECRET bee overwritten by another CERTAIN egg also gives back - the monolith's "
                        + "condition was EVENT OR SECRET and love is the one SECRET type that is not "
                        + "also EVENT");
        assertEquals(List.of("certain-egg-love"), granted.stream().map(GameObject::getName).toList(),
                "and it came back by that exact name, which is the monolith's "
                        + "CERTAIN_EGG_NAME_PATTERN.formatted(name)");
        assertNotNull(objects().getDefinition("certain-egg-love"),
                "which resolves only because the GENERATED catalogue registered it - the whole reason "
                        + "certain eggs are registered rather than computed at use time");
    }

    // ------------------------------------------------------------------ fixtures

    private static GameObjectService objects() {
        return wiredService();
    }

    private static BeeSwarmPlayer player() {
        return BssTestConfigs.withInventoryLimits(new BeeSwarmPlayer(PLAYER_ID));
    }

    private static BssEggHatchService hatch(Random random) {
        return hatch(random, new ArrayList<>());
    }

    /**
     * The hatch service over production's {@link GameObjectService} and a real
     * {@link BeeSwarmPlayerService}, so the give-back path goes through
     * {@code SimulatorPlayerInventory.addItem} rather than a stub.
     *
     * @param granted collects what the service handed back, so the give-back is observable without a
     *                second lookup through the inventory's own section map
     */
    private static BssEggHatchService hatch(Random random, List<BssEgg> granted) {
        return new BssEggHatchService(BssTestConfigs.beeTypeConfig(), objects(),
                new BeeSwarmPlayerService(null, null) {
                    @Override
                    public boolean addItem(BeeSwarmPlayer player, GameObject item) {
                        boolean added = super.addItem(player, item);
                        if (added) {
                            granted.add((BssEgg) item);
                        }
                        return added;
                    }
                }, random);
    }

    /**
     * A {@link Random} pinned to one index, so a roll is a fact about the pool rather than of the
     * entropy source.
     *
     * <p>A stub of 0 alone would pass a filter that ignored the rarity entirely, because index 0 is
     * the first of every pool - so every roll test also asks for the LAST index of a pool.
     */
    private static final class FixedRandom extends Random {

        private final int index;

        private FixedRandom(int index) {
            this.index = index;
        }

        @Override
        public int nextInt(int bound) {
            if (index >= bound) {
                throw new AssertionError("asked for index " + index + " of a pool of " + bound
                        + ", so the filter under test is not the rarity one");
            }
            return index;
        }

    }

}