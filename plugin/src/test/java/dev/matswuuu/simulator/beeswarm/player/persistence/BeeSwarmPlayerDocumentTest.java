package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.number.BigNumber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeSwarmPlayerDocumentTest {

    private static final UUID ID = UUID.randomUUID();
    private static final double EPSILON = 1e-9;

    /**
     * The one global registration {@code SimulatorModule.preInit()} owns and a unit test cannot run.
     *
     * <p><b>This class used to inherit it by accident, and the accident was load-bearing.</b>
     * {@code SimulatorPlayerInventory.getSection} resolves an item's section through
     * {@code GameObject.REGISTRY.getSubtype(item.getClass())} - a <b>static</b> registry - and gets
     * {@code null} for a class nothing has registered, so {@code addItem} throws
     * {@code NullPointerException: Cannot invoke "String.hashCode()" because <local2> is null}, a
     * message that names nothing. {@code BssShopTest} and {@code CollectionProgressBridgeTest} each
     * register it in their own {@code @BeforeAll} for this same reason, and
     * {@link #aPlayerHoldingABalanceWritesNoHoneyFieldButKeepsTheBalance()} passed here only because
     * one of those two happened to run first. Removing an unrelated test class is enough to change
     * JUnit's class order and expose it: this slice deleted {@code BssBadgeWiringTest} and the
     * failure appeared with a stack trace pointing at a balance nobody had touched.
     *
     * <p>So the dependency is now declared rather than inherited. Nothing about the assertions
     * changed; this makes the class runnable on its own, which is what it was never able to do.
     */
    @BeforeAll
    static void registerTheResourceObjectType() {
        GameObject.REGISTRY.registerSubtype(GameResource.TYPE, GameResource.class);
    }

    /**
     * A resource catalogue, built once for the class. {@code SimulatorPlayerInitializer} does this
     * at boot; a document test needs it only so that a balance can exist to be persisted.
     */
    private static GameObjectService gameObjects() {
        GameObjectService objects = new GameObjectService();
        objects.registerConfig(BssTestConfigs.resourceConfig());
        objects.registerFactory(new GameResourceFactory());
        return objects;
    }

    @Test
    void writeThenReadPreservesPollenAndBees() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        player.setPollen(42.5);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 3, 100L));

        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(ID, restored.getId());
        assertEquals(42.5, restored.getPollen(), EPSILON);
        assertEquals(1, restored.getBees().size());

        BeeSwarmPlayer.BeeEntry bee = restored.getBees().get(0);
        assertEquals("worker", bee.getType());
        assertEquals(3, bee.getLevel());
        assertEquals(100L, bee.getBond());
    }

    /**
     * Honey survives a save, and it now does it as a resource rather than as a field of this
     * document.
     *
     * <p><b>The name of the test it used to be part of is the change.</b> It was
     * {@code writeThenReadPreservesPollenHoneyAndBees}, and it called {@code player.setHoney(7.25)}
     * on a player holding no honey resource — which worked while {@code honey} was a field and
     * cannot work now, because {@code setHoney} writes the {@code honey} {@code GameResource} and
     * a bare {@code new BeeSwarmPlayer(id)} has none. The shop wave is what made that true: a shop
     * can only spend a balance the platform can see, so the balance became the resource.
     *
     * <p>So the field assertion moved to where it belongs and became a <em>document-level</em>
     * claim: {@link #thereIsNoHoneyFieldOnThisDocumentAnyMore()} pins the removal, and
     * {@code dev.matswuuu.simulator.beeswarm.shop.BssShopTest#honeyIsPersistedAsAResourceAndSurvivesASaveRoundTrip}
     * is the test that round-trips a balance through the real mapper — which is the only way to see
     * that {@code GameResourceDocument} resolves, that {@code read()} restores the inventory before
     * its own body runs, and that the balance is not clobbered afterwards.
     */
    @Test
    void aPlayerHoldingABalanceWritesNoHoneyFieldButKeepsTheBalance() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        GameResource balance = gameObjects().create(BeeSwarmPlayer.HONEY_RESOURCE);
        balance.setValue(new BigNumber(7.25));
        player.getInventory().setDefaultItemLimit(50);
        assertSame(balance, player.addResource(balance), "the fixture could not hold a balance");
        player.setPollen(42.5);

        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(42.5, restored.getPollen(), EPSILON);
        assertEquals(7.25, restored.getHoney(), EPSILON,
                "the balance went through the platform's own inventory document, which is what "
                        + "simulator-core's GameResourceDocument carries");
    }

    /**
     * The second store is gone, and this is the assertion that says so. A re-added {@code honey}
     * field would be a number the platform and the shop cannot see, and the old
     * {@code getHoney()} would have to choose between the two.
     */
    @Test
    void thereIsNoHoneyFieldOnThisDocumentAnymore() {
        for (var field : BeeSwarmPlayerDocument.class.getDeclaredFields()) {
            assertNotEquals("honey", field.getName(),
                    "BeeSwarmPlayerDocument declares a honey field again. Honey is a GameResource "
                            + "in the platform's inventory document since the shop landed, and a "
                            + "second copy here is a number nothing can spend");
        }
    }

    /**
     * The third store is gone, and this is the assertion that says so.
     *
     * <p><b>The second field ever removed from this document, and the first removal's test is the
     * model.</b> {@link #thereIsNoHoneyFieldOnThisDocumentAnymore()} did it for a number the
     * platform can see; this does it for a map of per-player progress nothing reads any more.
     * Reflected rather than swept from source, for that reason too: a declared field is a
     * {@code getBadges()} the compiler can see, whatever its name.
     *
     * <p><b>Documents already written keep their {@code badges} subtree, and that is the decision.</b>
     * There is no migration step and none is needed: this class's own header records that
     * {@code FAIL_ON_UNKNOWN_PROPERTIES} is off on the plugin's mapper, so a stored
     * {@code {"badges": {...}}} is read as an absent key and ignored — the identical claim
     * {@code honey} has carried since the shop wave removed it, and the identical good failure. A
     * player whose stored document still names twenty-three badges logs in, finds no badge anything
     * reads, and plays the game they had already earned.
     *
     * <p>The write side is where the bytes go, not whether anything breaks. Whether the stale key
     * outlives the next save depends on how {@code ru.cristalix.core}'s {@code PlayerDataService}
     * applies a whole-document serialisation, which is a server-only artifact {@code AGENTS.md}
     * forbids on this test classpath and which therefore cannot be asserted here. It is not a
     * correctness question either way: the key is unreadable by construction, since this class
     * declares no property for it.
     */
    @Test
    void thereIsNoBadgesFieldOnThisDocumentAnymore() {
        for (var field : BeeSwarmPlayerDocument.class.getDeclaredFields()) {
            assertNotEquals("badges", field.getName(),
                    "BeeSwarmPlayerDocument declares a badges field again. The badge system was "
                            + "removed - package, config prefix, catalogue, the StatProvider that "
                            + "granted its bonuses and the per-player map on BeeSwarmPlayer - so a "
                            + "second copy here is a store of progress nothing can promote");
        }
    }

    /**
     * The fourth store is gone, and this is the assertion that says so.
     *
     * <p><b>The third field ever removed from this document, and it mirrors the two above rather
     * than inventing a shape.</b> {@link #thereIsNoHoneyFieldOnThisDocumentAnymore()} did it for a
     * number the platform can see and {@link #thereIsNoBadgesFieldOnThisDocumentAnymore()} for a map
     * of per-player progress nothing reads; this does it for a per-player <em>set</em> nothing
     * reads. Reflected rather than swept from source, for the same reason: a declared field is a
     * Lombok-generated {@code getCelebrationBunniesFound()} the compiler can see, whatever its name.
     *
     * <p><b>Documents already written keep their {@code celebrationBunniesFound} array, and that is
     * the decision.</b> No migration step and none is needed: {@code FAIL_ON_UNKNOWN_PROPERTIES} is
     * off on the plugin's mapper, so a stored {@code {"celebrationBunniesFound": [12, -40]}} is read
     * as an absent key and ignored — the identical claim {@code badges} and {@code honey} each
     * carry. A player whose stored document still names the bunnies they found logs in, finds no
     * bunny subsystem, and plays the game they had already earned.
     *
     * <p>What it cost was nothing that was ever reachable: the set only moved in the celebration's
     * own NPC right-click handler, and reaching that needed a bunny standing, which needed the
     * sweep to fire, and {@code configs/celebration.yml}'s window closed in May 2025. So it was
     * always written as an empty array. The stale key's survival across the next save is not
     * answerable from this classpath for {@code honey}'s and {@code badges}'s reason.
     */
    @Test
    void thereIsNoCelebrationBunniesFoundFieldOnThisDocumentAnymore() {
        for (var field : BeeSwarmPlayerDocument.class.getDeclaredFields()) {
            assertNotEquals("celebrationBunniesFound", field.getName(),
                    "BeeSwarmPlayerDocument declares a celebrationBunniesFound field again. The "
                            + "celebration system was removed - package, config prefix, the "
                            + "composition root's sweep and its Wada seams, and the per-player set "
                            + "on BeeSwarmPlayer - so a second copy here is a store of progress "
                            + "nothing can consume");
        }
    }
    /**
     * A later mutation is not visible <em>through the document</em>: {@code write} snapshots each
     * entry rather than aliasing it, so the document keeps what the player had at save time.
     *
     * <p>This is a policy about what a document means, not a thread-safety measure. The platform
     * serialises on the main thread, on the line after {@code toDocument()} returns, so nothing can
     * race the copy in the first place.
     */
    @Test
    void writeCopiesTheBeesSoALaterMutationIsNotVisibleThroughTheDocument() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        BeeSwarmPlayer.BeeEntry bee = new BeeSwarmPlayer.BeeEntry("worker", 3, 100L);
        player.getBees().add(bee);

        document.write(player);
        bee.setBond(999L);
        player.getBees().clear();

        assertEquals(1, document.getBees().size());
        assertEquals(100L, document.getBees().get(0).getBond());
    }

    /** The mirror image: a restored player owns its bees, so editing them cannot rewrite the document. */
    @Test
    void readCopiesTheBeesSoTheRestoredPlayerDoesNotShareTheDocumentsEntries() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("queen", 7, 5L));
        document.write(player);

        BeeSwarmPlayer restored = document.read();
        restored.getBees().get(0).setBond(0L);

        assertEquals(5L, document.getBees().get(0).getBond());
        assertNotSame(document.getBees().get(0), restored.getBees().get(0));
    }

    /**
     * A brand new account, or one whose stored document predates a field, produces a document with
     * nothing in it. Reading that must not throw and must not hand back a null bee list, because
     * every caller of {@code getBees()} would then need its own null check.
     */
    @Test
    void readingAnEmptyDocumentYieldsAnEmptyPlayer() {
        BeeSwarmPlayer restored = new BeeSwarmPlayerDocument().read();

        assertEquals(0.0, restored.getPollen(), EPSILON);
        // Honey is a resource, and an empty document has none: getHoney() answers 0 rather than
        // throwing, because a throw here would land in SafeScheduler.guard and cost a tick. See
        // BeeSwarmPlayer's javadoc.
        assertEquals(0.0, restored.getHoney(), EPSILON);
        assertTrue(restored.getBees().isEmpty());
    }

    /**
     * An <em>explicit</em> null is a different path from an absent key. {@code @Data} generates a
     * public {@code setBees}, so Jackson calls it with null for a stored {@code {"bees": null}} and
     * the field initialiser never runs. Without a guard the read throws, and the player cannot
     * log in at all rather than merely starting with no bees.
     */
    @Test
    void readingADocumentWithAnExplicitNullBeesKeyYieldsAnEmptyPlayer() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.setBees(null);

        BeeSwarmPlayer restored = document.read();

        assertTrue(restored.getBees().isEmpty());
    }

    @Test
    void factoryCreatesPlayersWithTheGivenIdAndDeclaresTheDocument() {
        BeeSwarmPlayerFactory factory = new BeeSwarmPlayerFactory();

        assertEquals(BeeSwarmPlayerDocument.class, factory.getDocumentClass());
        assertEquals(ID, factory.createPlayer(ID).getId());
    }

    /**
     * {@code getDocumentClass()} is the read path — {@code PlayerDataLoadEventListener} hands it to
     * {@code objectMapper.convertValue} — and {@link BeeSwarmPlayer#toDocument()} is the write path.
     * If the two ever name different classes, a save writes a shape the load cannot rebuild.
     */
    @Test
    void theDocumentAPlayerProducesIsTheOneTheFactoryDeclares() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);

        assertEquals(new BeeSwarmPlayerFactory().getDocumentClass(), player.toDocument().getClass());
    }

}
