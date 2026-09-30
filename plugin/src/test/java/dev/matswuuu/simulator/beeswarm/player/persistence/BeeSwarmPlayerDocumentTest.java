package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.item.BssTestConfigs;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.resource.GameResource;
import dev.matswuuu.simulator.game.resource.GameResourceFactory;
import dev.matswuuu.simulator.number.BigNumber;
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
