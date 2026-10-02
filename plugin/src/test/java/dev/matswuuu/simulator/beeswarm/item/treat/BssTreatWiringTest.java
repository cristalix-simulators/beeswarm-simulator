package dev.matswuuu.simulator.beeswarm.item.treat;

import dev.matswuuu.simulator.beeswarm.bee.BssBeeColor;
import dev.matswuuu.simulator.beeswarm.bee.ServerBee;
import dev.matswuuu.simulator.beeswarm.config.ConfigResourcesTest;
import dev.matswuuu.simulator.beeswarm.item.BssItemWiringTest;
import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.item.treat.config.BssTreatConfig;
import dev.matswuuu.simulator.beeswarm.item.treat.persistent.BssTreatDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.stat.BeeStatNames;
import dev.matswuuu.simulator.beeswarm.util.BeeUtil;
import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.stat.FlatStat;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The treat family: the four registrations, the save round trip, and <b>bond moving for the first
 * time since Task 8</b>.
 *
 * <h2>The pattern is {@code BssSpecialItemWiringTest}'s and {@code BssEggWiringTest}'s</h2>
 *
 * <p>Assert the graph is safe to run, then remove each registration in turn and assert the
 * <b>specific</b> failure it costs. Every "the registration is there" claim is paired with an "and here
 * is what its absence costs", because a test that reads
 * {@code GameObjectDocument.REGISTRY.getSubclass("treat")} and asserts non-null proves the line is
 * present and would keep passing the day it stopped meaning anything. <b>Each removal is asserted to
 * have applied</b> before the save is driven — a mutation that silently did nothing has happened in
 * this project, and a mutation that proves nothing is worse than no mutation.
 *
 * <h2>Why the bond assertions are the point of this class</h2>
 *
 * <p>{@code BeeEntry.bond} was read by {@link ServerBee#getBond()} and written by nothing, so every bee
 * on this platform had been level 1 and the {@code rate × t × step} economy had been a constant. Each
 * assertion below names the claim it is the proof of, and
 * {@link #aFeedSaturatesRatherThanWrappingARollbackOfBond()} covers the one arithmetic decision that
 * is a divergence from the monolith rather than a transcription.
 */
class BssTreatWiringTest {

    private static final UUID PLAYER_ID = new UUID(14, 14);
    private static final double EPSILON = 1e-9;

    @BeforeAll
    static void installGlobals() {
        GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        GameObjectDocument.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreatDocument.class);
    }

    /** The wiring the composition root builds: the config, then the one factory. */
    private static GameObjectService wiredService() {
        GameObjectService service = new GameObjectService();
        service.registerConfig(BssTestConfigs.treatConfig());
        service.registerFactory(new TreatItemFactory());
        return service;
    }

    // ------------------------------------------------------------------ the registrations

    @Test
    void theTreatIsRegisteredInBothRegistries() {
        assertSame(BssTreat.class, GameObject.REGISTRY.getSubclass(BssTreat.TYPE),
                "GameObject.REGISTRY is what SimulatorPlayerInventory.getSection and "
                        + "GameObjectDocument.from read, and without the entry the first addItem "
                        + "throws an NPE naming nothing");
        assertSame(BssTreatDocument.class, GameObjectDocument.REGISTRY.getSubclass(BssTreat.TYPE),
                "GameObjectDocument.REGISTRY is what GameObjectDocument.from resolves a document "
                        + "class with, and it is a DIFFERENT map from the one above. Its absence is "
                        + "silent at boot and throws \"Unknown object type: treat\" on the first "
                        + "player's save");
        assertEquals(BssTreat.TYPE, GameObject.REGISTRY.getSubtype(BssTreat.class),
                "and the reverse lookup, which is how getType() finds the section");
    }

    @Test
    void removingTheDocumentRegistrationBreaksTheFirstSaveByName() {
        GameObjectDocument.REGISTRY.getRegistry().remove(BssTreat.TYPE);
        try {
            assertNull(GameObjectDocument.REGISTRY.getSubclass(BssTreat.TYPE),
                    "the entry really is out, or this test proves nothing");
            BssTreat treat = wiredService().create("treat");

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> GameObjectDocument.from(treat));
            assertTrue(thrown.getMessage().contains("Unknown object type"),
                    "the platform's own message, which is the whole point - it names the type string "
                            + "rather than a class: " + thrown.getMessage());
        } finally {
            GameObjectDocument.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreatDocument.class);
        }
        assertNotNull(GameObjectDocument.REGISTRY.getSubclass(BssTreat.TYPE),
                "and the registration is back, or the rest of this class would be testing a "
                        + "different graph");
    }

    @Test
    void removingTheObjectRegistrationBreaksTheFirstSaveWithANullType() {
        GameObject.REGISTRY.getRegistry().remove(BssTreat.TYPE);
        try {
            assertNull(GameObject.REGISTRY.getSubclass(BssTreat.TYPE),
                    "the entry really is out, or this test proves nothing");
            BssTreat treat = new BssTreat();
            treat.setName("treat");

            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    () -> GameObjectDocument.from(treat));
            assertTrue(thrown.getMessage().contains("Unknown object type: null"),
                    "GameObjectDocument.from reads GameObject.REGistry FIRST to learn the type "
                            + "string, and an unregistered class gets a null there rather than a "
                            + "throw - so the message names null, which is a different defect with a "
                            + "different fix: " + thrown.getMessage());
        } finally {
            GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);
        }
        assertNotNull(GameObject.REGISTRY.getSubclass(BssTreat.TYPE),
                "and the registration is back");
    }

    @Test
    void aMissingConfigAndAMissingFactoryAreBothNamed() {
        GameObjectService noConfig = new GameObjectService();
        noConfig.registerFactory(new TreatItemFactory());
        IllegalStateException noConfigThrown = assertThrows(IllegalStateException.class,
                () -> noConfig.create("treat"));
        assertTrue(noConfigThrown.getMessage().contains("treat"), noConfigThrown.getMessage());

        GameObjectService noFactory = new GameObjectService();
        noFactory.registerConfig(BssTestConfigs.treatConfig());
        IllegalArgumentException noFactoryThrown = assertThrows(IllegalArgumentException.class,
                () -> noFactory.create("treat"));
        assertTrue(noFactoryThrown.getMessage().contains("TreatDefinition"),
                noFactoryThrown.getMessage());
    }

    @Test
    void theCompositionRootRegistersTheTreatInThatOrder() {
        String registerBeans = BssItemWiringTest.registerBeansBody();

        int objectSubtype = registerBeans.indexOf(
                "GameObject.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreat.class);");
        int documentSubtype = registerBeans.indexOf(
                "GameObjectDocument.REGISTRY.registerSubtype(BssTreat.TYPE, BssTreatDocument.class);");
        int config = registerBeans.indexOf(
                "gameObjectService.registerConfig(configModule.getTreatConfig());");
        int factory = registerBeans.indexOf(
                "gameObjectService.registerFactory(new TreatItemFactory());");

        assertTrue(objectSubtype >= 0,
                "BeeSwarmSimulatorModule.registerBeans() no longer registers the treat in "
                        + "GameObject.REGISTRY:\n" + registerBeans);
        assertTrue(documentSubtype > objectSubtype,
                "the document subtype must follow the object subtype:\n" + registerBeans);
        assertTrue(config > documentSubtype,
                "the config must follow the document subtype:\n" + registerBeans);
        assertTrue(factory > config,
                "the factory must follow the config:\n" + registerBeans);
    }

    @Test
    void theConfigModuleRegistersTheTreatPrefix() {
        String source = BssItemWiringTest.readSource("BeeSwarmConfigModule.java");
        assertTrue(source.contains("BssTreatConfig.class, \"simulator.beeswarm.item.base.treat\""),
                "BeeSwarmConfigModule must bind BssTreatConfig at the prefix the migration tool "
                        + "reserved. Without it reload() never binds the catalogue and "
                        + "gameObjectService.create(\"treat\") throws for everyone:\n" + source);
    }

    @Test
    void thePluginRegistersTheTreatDocumentsNamedType() {
        String init = BssItemWiringTest.readSource("BeeSwarmSimulatorPlugin.java");
        assertTrue(init.contains("new NamedType(BssTreatDocument.class, BssTreat.TYPE)"),
                "BeeSwarmSimulatorPlugin.init() must register the treat document's NamedType on the "
                        + "platform's ObjectMapper, or a stored treat cannot be read back:\n" + init);
    }

    @Test
    void theCompositionRootHoldsNoFieldForTheFeeder() {
        // The composition root's rule: a service nothing reads is a lie the compiler cannot catch.
        // The feeder's reader in the monolith was UserUseSlotItemEvent on bss:slot_item_use - a
        // client payload - and no payload listener is built here, so there is no reader through the
        // player initializer either.
        //
        // Asserted against the module's declared FIELD TYPES rather than against the three services
        // it hands out: that list is filtered to three types and could never contain
        // BssTreatFeedService under any edit, so asserting its absence there would pass whatever the
        // composition root did. The declared types cannot.
        assertFalse(BssItemWiringTest.declaredFieldTypes().contains("BssTreatFeedService"),
                "BeeSwarmSimulatorModule declares a field of type BssTreatFeedService. It should be "
                        + "a statement with no assignment in registerBeans(), exactly as "
                        + "AbilityService is - a field for it is the lie the composition root exists "
                        + "to prevent");
    }

    // ------------------------------------------------------------------ the catalogue

    @Test
    void allNineMonolithTreatsAreHereWithTheirOwnBonds() {
        assertEquals(9, BssTestConfigs.treatConfig().get().getTreats().size(),
                "beeswarm/item/treat.yml declared nine entries at e08774ee and all nine are here");

        assertEquals(25L, bond("sunflower-seed"));
        assertEquals(25L, bond("strawberry"));
        assertEquals(25L, bond("pineapple"));
        assertEquals(25L, bond("blueberry"));
        assertEquals(25L, bond("coconut"));
        assertEquals(25L, bond("moon-charm"));
        assertEquals(500L, bond("neon-berry"), "the monolith's neon-berry, verbatim");
        assertEquals(1000L, bond("star-treat"), "the monolith's star-treat, verbatim");
        assertEquals(1L, bond("treat"),
                "the plainest treat in the game is worth ONE bond in the monolith. It is carried "
                        + "rather than defaulted because it is a balance choice the file's author "
                        + "made, and a defaultValue of 1 would make the entry undeletable");

        BssTreat created = wiredService().create("star-treat");
        assertEquals(1000L, created.getBond(),
                "create() runs normalize, so a created treat already carries its bond - without that, "
                        + "a treat bought from the shop could not be fed until the player's next "
                        + "login");
        assertEquals("star-treat", created.getDisplayName(),
                "and the display name falls back to the slug, because the monolith's i18n pattern has "
                        + "no equivalent here");
        assertEquals("", created.getDescription(),
                "and the description is the empty string rather than a null the client must render");
    }

    private static long bond(String name) {
        TreatDefinition definition = BssTestConfigs.treatConfig().get().getTreatsByName().get(name);
        assertNotNull(definition, "simulator.beeswarm.item.base.treat declares no treat named '"
                + name + "'. The names are the monolith's verbatim, and BssBeeColor's favourites are "
                + "pinned against this same catalogue");
        return definition.getBond();
    }

    @Test
    void twoTreatsWithOneNameAreAStartupFailure() {
        BssTreatConfig config = BssTestConfigs.treatConfig().get();
        int size = config.getTreats().size();
        config.getTreats().add(config.getTreats().get(1));
        try {
            IllegalStateException thrown = assertThrows(IllegalStateException.class,
                    config::getTreatsByName);
            assertTrue(thrown.getMessage().contains("Two treats"),
                    "and the message names the defect rather than leaving one of the two "
                            + "unreachable through GameObjectService.create");
        } finally {
            config.getTreats().subList(size, config.getTreats().size()).clear();
        }
        assertEquals(size, config.getTreats().size(), "and the fixture is restored");
    }

    @Test
    void aTreatIsCountableAndThatIsLoadBearing() {
        BssTreat treat = wiredService().create("treat");
        assertInstanceOf(CountableItem.class, treat,
                "UseItemHandler.takeItem REMOVES THE WHOLE ENTRY for an object that is not a "
                        + "CountableItem and subtracts from the stack for one that is - so a treat "
                        + "that were not countable would have a player's forty treats destroyed by "
                        + "one feed of one. The branch is at UseItemHandler in the resolved "
                        + "dev.matswuuu.simulator:plugin:1.0.0-SNAPSHOT jar, read with javap");
        assertEquals(1.0, treat.getQuantity().toDouble(), EPSILON,
                "and the default quantity is one, so two copies of one name merge into a stack of two "
                        + "rather than an NPE in addItem's CountableItem branch");

        treat.setQuantity(null);
        assertEquals(1.0, treat.getQuantity().toDouble(), EPSILON,
                "setQuantity(null) coerces to one rather than storing the null, for the same reason");
    }

    // ------------------------------------------------------------------ the save round trip

    @Test
    void aTreatSurvivesTheSaveAndTheRestore() {
        BssTreat treat = wiredService().create("strawberry");
        treat.setQuantity(new BigNumber(40));

        BssTreatDocument document = GameObjectDocument.from(treat);
        assertEquals("strawberry", document.getName());
        assertNotNull(document.getQuantity(),
                "the stack count is persisted because nothing else holds it - the definition says one "
                        + "and the inventory is the only other place it lives");
        assertEquals(40.0,
                dev.matswuuu.simulator.game.BigNumberDocument.to(document.getQuantity()).toDouble(),
                EPSILON,
                "and forty is what went in, not the definition's one. Read back through "
                        + "BigNumberDocument.to rather than off getMantissa(), because a BigNumber is a "
                        + "mantissa and an exponent - forty is stored as 4.0 x 10^1 - so an assertion "
                        + "against the mantissa would be asserting the encoding rather than the "
                        + "count");

        BssTreat restored = GameObjectDocument.to(document);
        assertEquals("strawberry", restored.getName());
        assertEquals(40.0, restored.getQuantity().toDouble(), EPSILON);
        assertNull(restored.getBond(),
                "and the bond comes back NULL, which is exactly why the document stores only the name "
                        + "and the count: the bond is config, so SimulatorPlayerInitializer's normalize "
                        + "is what puts it back, and until it runs a feed is REFUSED rather than "
                        + "silently worth zero");
    }

    @Test
    void aTreatDocumentWithNoQuantityRestoresAsOneRatherThanThrowing() {
        BssTreatDocument document = new BssTreatDocument();
        document.setName("treat");
        assertNull(document.getQuantity(),
                "a document with no quantity is what a save from before this field existed holds");

        BssTreat restored = GameObjectDocument.to((GameObjectDocument<BssTreat>)
                (GameObjectDocument<?>) document);
        assertEquals(1.0, restored.getQuantity().toDouble(), EPSILON,
                "and it restores as one rather than throwing an NPE out of BigNumberDocument.to(null) "
                        + "- a player whose save predates the stack count should load, not fail");
    }

    @Test
    void normalizeIsIdempotentAndDoesNotTouchTheQuantity() {
        GameObjectService service = wiredService();
        BssTreat treat = service.create("blueberry");
        treat.setQuantity(new BigNumber(7));

        service.normalize(treat);
        service.normalize(treat);
        service.normalize(treat);

        assertEquals(7.0, treat.getQuantity().toDouble(), EPSILON,
                "three normalizes and the stack is still seven. BssSpecialItemFactory's rule: the "
                        + "quantity is the one field that is not config, so copying it here would "
                        + "refund a treat on every login and every /sim reload");
        assertEquals(25L, treat.getBond(),
                "and the bond is re-applied every time, which is what makes a /sim reload that changes "
                        + "a treat's worth reach the ones already sitting in an inventory");
    }

    // ------------------------------------------------------------------ bond moves

    /**
     * THE claim of this slice: a treat writes bond, the bond is the persisted one, and the level and
     * the speed both follow.
     */
    @Test
    void aTreatWritesBondAndTheBeeLevelAndSpeedFollow() {
        BeeSwarmPlayer player = playerWithBee("basic");
        // Snapshot, because a ServerBee is a LIVE VIEW over the entry rather than a copy of it -
        // ServerBee's own javadoc says it holds the persisted identity the flight belongs to - so
        // reading `before.getSpeed()` after the feed would read the fed value and the comparison
        // would be trivially false. That is not a hypothetical: it is the first version of this test.
        ServerBee before = new ServerBee(player.getBees().get(0));
        assertEquals(0L, before.getBond());
        assertEquals(1, before.getLevel(),
                "a bee at bond 0 is level 1, and this is the state EVERY bee in this project has been "
                        + "in since Task 8 - nothing wrote bond");
        float speedBefore = before.getSpeed();

        Optional<BeeSwarmPlayer.BeeEntry> fed =
                feedService().feed(wiredService().create("neon-berry"), player, 0, 4L);
        assertTrue(fed.isPresent(),
                "a feed of four neon berries against a valid roster is not refused");

        assertEquals(2000L, player.getBees().get(0).getBond(),
                "four treats at 500 bond each, and this is the field BeeSwarmPlayerDocument stores, so "
                        + "it is the number that survives a restart");
        assertEquals(BeeUtil.getBeeLevel(2000L), player.getBees().get(0).getLevel(),
                "and the STORED LEVEL moved with it. Both are persisted, bond is authoritative and "
                        + "level is derived, so a writer that moved one and not the other would leave "
                        + "BeeEntry#copy() honest and the player's document lying. The expected value "
                        + "is read from the curve rather than written as a literal, so a curve change "
                        + "updates this assertion instead of making it lie");

        ServerBee after = new ServerBee(fed.get());
        assertEquals(2000L, after.getBond(), "and the flying bee reads the new bond");
        assertEquals(BeeUtil.getBeeLevel(2000L), after.getLevel(),
                "so ServerBee.getLevel() - which derives from bond rather than from the stored level - "
                        + "agrees");
        assertTrue(after.getSpeed() > speedBefore,
                "and therefore so does its step size, which is the whole economic claim: "
                        + "BeeUtil.getSpeed turns a level into a step, a step into travel, travel into "
                        + "arrivals and arrivals into honey. Before this slice every bee's speed was "
                        + "the level-1 speed forever");
    }

    @Test
    void aFeedAccumulatesRatherThanReplacing() {
        BeeSwarmPlayer player = playerWithBee("basic");
        BssTreatFeedService service = feedService();
        BssTreat treat = wiredService().create("strawberry");

        service.feed(treat, player, 0, 2L);
        assertEquals(50L, player.getBees().get(0).getBond());
        service.feed(treat, player, 0, 3L);
        assertEquals(125L, player.getBees().get(0).getBond(),
                "two feeds of the same treat ADD: the monolith's increaseBond was "
                        + "`bee.getBond() + b` and bond is cumulative. A writer that assigned would "
                        + "make the second feed worth exactly one and silently eat the first");
    }

    @Test
    void aFavouriteTreatEarnsTheMonolithsDoubleAndANonFavouriteDoesNot() {
        BeeSwarmPlayer colourless = playerWithBee("basic");
        feedService().feed(wiredService().create("sunflower-seed"), colourless, 0, 1L);
        assertEquals(50L, colourless.getBees().get(0).getBond(),
                "25 bond times favouriteTreatMultiplier of 2 is 50 - the monolith's getFeedXp, and "
                        + "exactly 50 rather than 50.0 because the multiplier is applied BEFORE the "
                        + "BOND_TREATS multiply and the Math.round, in the monolith's order");

        BeeSwarmPlayer plain = playerWithBee("basic");
        feedService().feed(wiredService().create("treat"), plain, 0, 1L);
        assertEquals(1L, plain.getBees().get(0).getBond(),
                "the plain `treat` is no colour's favourite, so it is worth its own single bond and "
                        + "nothing more");

        assertEquals(2L, BssTestConfigs.beeFeedConfig().get().getFavouriteTreatMultiplier(),
                "the monolith's favourite-treat-multiplier: 2, read off the shipped file. It has its "
                        + "own prefix because ConfigurationService binds one class at one prefix and "
                        + "simulator.beeswarm.bee is BssBeeTypeConfig's - see BssBeeFeedConfig");
    }

    @Test
    void aBlueBeePrefersBlueberryAndARedBeePrefersStrawberry() {
        assertEquals(50L, feedOnce("bumble", "blueberry"),
                "bumble is BLUE and BLUE's only favourite is blueberry");
        assertEquals(25L, feedOnce("bumble", "strawberry"),
                "and the same bee fed a RED's favourite gets no multiplier at all");
        assertEquals(50L, feedOnce("red", "strawberry"), "red is RED");
    }

    private static long feedOnce(String beeType, String treatName) {
        BeeSwarmPlayer player = playerWithBee(beeType);
        feedService().feed(wiredService().create(treatName), player, 0, 1L);
        return player.getBees().get(0).getBond();
    }

    /**
     * {@code BOND_TREATS} is read BARE, which is the monolith's own multiplication and the opposite
     * of this platform's {@code percent} convention.
     */
    @Test
    void bondTreatsIsReadBareAndNotAsOnePlusTheValue() {
        BeeSwarmPlayer plain = playerWithBee("basic");
        feedService().feed(wiredService().create("coconut"), plain, 0, 1L);
        assertEquals(25L, plain.getBees().get(0).getBond(),
                "at the shipped BOND_TREATS of 1.0 a treat is worth its own bond, and withRealStats "
                        + "is what makes getStatValue compose rather than throw");

        BeeSwarmPlayer doubled = playerWithBee("basic");
        FlatStat bonus = new FlatStat();
        bonus.setName(BeeStatNames.BOND_TREATS);
        bonus.setValue(1.0);
        doubled.getStats().get(BeeStatNames.BOND_TREATS).merge(bonus);
        doubled.invalidateStatCache();
        assertEquals(2.0, doubled.getStatValue(BeeStatNames.BOND_TREATS).toDouble(), EPSILON,
                "the merged value really is 2.0 before the feed, so the assertion below is about the "
                        + "feed's arithmetic and not about the fixture");

        feedService().feed(wiredService().create("coconut"), doubled, 0, 1L);
        assertEquals(50L, doubled.getBees().get(0).getBond(),
                "at BOND_TREATS 2.0 a treat is worth double: `bond * stat` and NOT "
                        + "`bond * (1 + stat)`. The platform's percent convention does not govern a "
                        + "stat that stat-monolith.yml declares `type: flat`, and the monolith "
                        + "multiplied by the raw value in both getFeedXp overloads");
    }

    @Test
    void aFeedOfNothingOrNoSuchBeeIsRefusedAndWritesNothing() {
        BeeSwarmPlayer player = playerWithBee("basic");
        BssTreatFeedService service = feedService();
        BssTreat treat = wiredService().create("treat");

        assertTrue(service.feed(treat, player, 0, 0L).isEmpty(),
                "zero treats feed nothing. The monolith took Math.abs(amount); refusing is the honest "
                        + "reading, because a negative count is a client whose state is wrong and "
                        + "feeding its absolute value would hide that");
        assertTrue(service.feed(treat, player, 0, -5L).isEmpty(), "and so does a negative count");
        assertTrue(service.feed(treat, player, 3, 1L).isEmpty(),
                "an index past the end of the roster is refused rather than an IndexOutOfBounds");
        assertTrue(service.feed(treat, player, -1, 1L).isEmpty(), "and so is a negative one");
        assertEquals(0L, player.getBees().get(0).getBond(),
                "and NONE of the four wrote anything. A refusal has to leave the bee exactly as it "
                        + "was, or the player is fed for free");
    }

    @Test
    void aBeeWhoseTypeTheCatalogueLostIsRefusedRatherThanFedForFree() {
        BeeSwarmPlayer player = playerWithBee("basic");
        player.getBees().set(0, new BeeSwarmPlayer.BeeEntry("a-bee-that-was-deleted", 1, 0L));

        assertTrue(feedService().feed(wiredService().create("treat"), player, 0, 1L).isEmpty(),
                "requireByName would throw, and this is a per-press path, so it is refused and named "
                        + "instead - the BssEggHatchService shape");
        assertEquals(0L, player.getBees().get(0).getBond());
    }

    /**
     * The one arithmetic decision in this slice that is a <b>divergence</b>, and both halves of it.
     */
    @Test
    void aFeedSaturatesRatherThanWrappingARollbackOfBond() {
        BeeSwarmPlayer player = playerWithBee("basic");
        // star-treat is 1000 bond and `basic` is COLORLESS, whose favourites are sunflower-seed and
        // pineapple, so no multiplier: 1000 x (Long.MAX_VALUE / 1000 + 1) crosses 2^63.
        feedService().feed(wiredService().create("star-treat"), player, 0, Long.MAX_VALUE / 1000L + 1L);

        long bond = player.getBees().get(0).getBond();
        assertEquals(Long.MAX_VALUE, bond,
                "the multiply SATURATES. The monolith wrote `bee.getBond() + b` on a long, which "
                        + "wraps to a negative - and its own Bee.getBond() answered Long.MAX_VALUE for "
                        + "any negative field, so the overflow was already observable in play as "
                        + "'maximum bond'. Writing the max is the same answer with a field that means "
                        + "it, and ServerBee.getBond()'s clamp stays a read-only guard");
        assertTrue(bond > 0, "and in particular the stored bond is never negative, which is the whole "
                + "reason for saturating rather than wrapping: a negative would be laundered into a "
                + "permanent Long.MAX_VALUE on the way to Mongo, which is what ServerBee's javadoc "
                + "says it chose not to do");
        assertEquals(BeeUtil.MAX_LEVEL, new ServerBee(player.getBees().get(0)).getLevel(),
                "and a bee at the ceiling reads as the ceiling, because BOND_PER_LEVEL's last key is "
                        + "Long.MAX_VALUE rather than a wrapped negative");
    }

    @Test
    void theSaturationHelpersAreExactAtTheBoundary() {
        // Pinned separately because the feed path only exercises the overflow side: a saturatingAdd
        // that returned Long.MAX_VALUE one short of the boundary would pass every test above and
        // silently cap a bee's bond.
        assertEquals(0L, BssTreatFeedService.saturatingAdd(0L, 0L));
        assertEquals(-5L, BssTreatFeedService.saturatingAdd(-10L, 5L),
                "a negative sum is a real answer and is not clamped");
        assertEquals(Long.MAX_VALUE - 1L, BssTreatFeedService.saturatingAdd(Long.MAX_VALUE - 2L, 1L),
                "one below the ceiling is still one below it");
        assertEquals(Long.MAX_VALUE, BssTreatFeedService.saturatingAdd(Long.MAX_VALUE, 1L));
        assertEquals(Long.MAX_VALUE, BssTreatFeedService.saturatingAdd(Long.MAX_VALUE, Long.MAX_VALUE));
        assertEquals(Long.MIN_VALUE, BssTreatFeedService.saturatingAdd(Long.MIN_VALUE, -1L),
                "and an underflow saturates DOWNWARD rather than wrapping to Long.MAX_VALUE, which "
                        + "would hand a player a maxed bee for free. Unreachable from feed, which adds "
                        + "two non-negative numbers, and handled anyway");

        assertEquals(0L, BssTreatFeedService.saturatingMultiply(0L, Long.MAX_VALUE));
        assertEquals(6L, BssTreatFeedService.saturatingMultiply(2L, 3L));
        assertEquals(-6L, BssTreatFeedService.saturatingMultiply(-2L, 3L),
                "a negative product is a real answer too");
        assertEquals(Long.MAX_VALUE, BssTreatFeedService.saturatingMultiply(Long.MAX_VALUE, 2L));
        assertEquals(Long.MAX_VALUE, BssTreatFeedService.saturatingMultiply(2L, Long.MAX_VALUE));
        assertEquals(0L, BssTreatFeedService.saturatingMultiply(-1L, 0L));
        assertEquals(Long.MAX_VALUE,
                BssTreatFeedService.saturatingMultiply(Long.MAX_VALUE, 1L),
                "and a product already at the ceiling is not moved");
        // 3037000499^2 == 9223372030926249001, the largest square below 2^63-1 that this shape can
        // reach; 3037000500^2 == 9223372037000250000, which does not fit. The pair is the boundary
        // Math.multiplyHigh has to resolve, and it returns a long - narrowing it to an int would
        // saturate both, quietly capping a bee's bond four orders of magnitude early.
        assertEquals(9223372030926249001L,
                BssTreatFeedService.saturatingMultiply(3037000499L, 3037000499L),
                "the largest product of this shape that still fits is NOT saturated");
        assertEquals(Long.MAX_VALUE,
                BssTreatFeedService.saturatingMultiply(3037000500L, 3037000500L),
                "and the next integer up is, because its square passes 2^63-1");
    }

    // ------------------------------------------------------------------ the bees' colours

    @Test
    void everyFavouriteTreatNameIsATreatThisCatalogueDeclares() {
        BssTreatConfig treats = BssTestConfigs.treatConfig().get();
        for (BssBeeColor colour : BssBeeColor.values()) {
            for (String favourite : colour.favoriteTreats()) {
                assertNotNull(treats.getTreatsByName().get(favourite),
                        "BssBeeColor." + colour + " lists '" + favourite + "' as a favourite treat, and "
                                + "simulator.beeswarm.item.base.treat declares no treat by that name. "
                                + "The monolith's bee.yml ALSO declared a favourite-food block "
                                + "holding the same three names and nothing read it - "
                                + "BeeService.getFeedXp asked Bee.Color.getFavoriteTreats(), the enum - "
                                + "so this constant is the only copy, and a treat renamed in the file "
                                + "without a change here would quietly stop being anybody's favourite");
            }
        }
        assertEquals(List.of("sunflower-seed", "pineapple"), BssBeeColor.COLORLESS.favoriteTreats(),
                "the monolith's Bee.Color verbatim, in its declaration order");
        assertEquals(List.of("blueberry"), BssBeeColor.BLUE.favoriteTreats());
        assertEquals(List.of("strawberry"), BssBeeColor.RED.favoriteTreats());
        assertFalse(BssBeeColor.COLORLESS.isFavoriteTreat("blueberry"),
                "and the lookup is case-sensitive string equality, which is what the monolith's "
                        + "favoriteTreats.contains(treat.getName()) did");
        assertFalse(BssBeeColor.COLORLESS.isFavoriteTreat(null),
                "a treat with no name is not a favourite of anything, and that is answered rather than "
                        + "thrown on: the name comes off a document an old save can leave incomplete");
    }

    // ------------------------------------------------------------------ the no-stat claim

    /**
     * This prefix grants no stat, so it must stay out of {@code STAT_REFERENCING_PREFIXES} — and that
     * guard <em>fails</em> any listed prefix yielding zero references, so listing it would be a build
     * failure rather than coverage. Both halves are asserted, and the walk goes up the hierarchy,
     * which is the vacuity Task 23 found in this project's own collector.
     */
    @Test
    void theTreatGrantsNoStatAndSoThisIsNotAStatReferencingPrefix() {
        List<String> statFields = new ArrayList<>();
        for (Class<?> type = BssTreat.class;
             type != null && type.getName().startsWith("dev.matswuuu.simulator.");
             type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                if (dev.matswuuu.simulator.stat.Stat.class.isAssignableFrom(field.getType())) {
                    statFields.add(type.getSimpleName() + "." + field.getName());
                }
            }
        }
        assertEquals(List.of(), statFields,
                "BssTreat gained a Stat-typed field (" + statFields + "). The monolith's Treat "
                        + "extended InventoryItem and declared no buffs, so there is nothing to grant; "
                        + "a Stat here would make the prefix stat-referencing and its type would also "
                        + "have to match simulator.stat's or Stat.canMerge would drop it silently");

        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.item.base.treat"),
                "simulator.beeswarm.item.base.treat is in STAT_REFERENCING_PREFIXES. That test FAILS "
                        + "any listed prefix yielding zero references, so listing a prefix which "
                        + "grants no stat is a build failure, not coverage");
        assertFalse(statReferencingPrefixes().contains("simulator.beeswarm.bee.feed"),
                "and neither is simulator.beeswarm.bee.feed, which holds one integer");
    }

    /** {@code ConfigResourcesTest}'s guard list, read as a value. */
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

    // ------------------------------------------------------------------ fixtures

    private static BssTreatFeedService feedService() {
        return new BssTreatFeedService(BssTestConfigs.beeTypeConfig(),
                BssTestConfigs.beeFeedConfig());
    }

    /**
     * A player holding one bee, with {@code registerStats} run.
     *
     * <p>{@code withRealStats} is load-bearing and not decoration:
     * {@code SimulatorPlayer}'s default {@code StatNormalizer} takes the BASE stat's value and
     * discards the composed result, so on a player nothing ever registered, {@code getStatValue} for
     * {@code BOND_TREATS} either throws or reads zero and every bond assertion above would fail for
     * the same uninteresting reason.
     */
    private static BeeSwarmPlayer playerWithBee(String beeType) {
        BeeSwarmPlayer player = BssTestConfigs.withBalance(new BeeSwarmPlayer(PLAYER_ID), 0.0);
        BssTestConfigs.withRealStats(player);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry(beeType, 1, 0L));
        return player;
    }

}