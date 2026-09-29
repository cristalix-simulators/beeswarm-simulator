package dev.matswuuu.simulator.beeswarm.player.persistence;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerFactory;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BeeSwarmPlayerDocumentTest {

    private static final UUID ID = UUID.randomUUID();
    private static final double EPSILON = 1e-9;

    @Test
    void writeThenReadPreservesPollenHoneyAndBees() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);
        player.setPollen(42.5);
        player.setHoney(7.25);
        player.getBees().add(new BeeSwarmPlayer.BeeEntry("worker", 3, 100L));

        document.write(player);
        BeeSwarmPlayer restored = document.read();

        assertEquals(ID, restored.getId());
        assertEquals(42.5, restored.getPollen(), EPSILON);
        assertEquals(7.25, restored.getHoney(), EPSILON);
        assertEquals(1, restored.getBees().size());

        BeeSwarmPlayer.BeeEntry bee = restored.getBees().get(0);
        assertEquals("worker", bee.getType());
        assertEquals(3, bee.getLevel());
        assertEquals(100L, bee.getBond());
    }

    /**
     * {@code toDocument()} hands the document to the persistence layer, which serialises it on
     * another thread some time later. If the document shared the player's own {@code BeeEntry}
     * instances, every bond a bee earned in between would be written whether or not it was meant
     * to be - and a bond spent in between would be silently resurrected.
     */
    @Test
    void writeCopiesTheBeesSoLaterMutationCannotReachTheDocument() {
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

    /** The mirror image: a restored player owns its bees, so editing them cannot rewrite history. */
    @Test
    void readCopiesTheBeesSoTheDocumentAndThePlayerDoNotShareThem() {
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
        assertEquals(0.0, restored.getHoney(), EPSILON);
        assertTrue(restored.getBees().isEmpty());
    }

    @Test
    void factoryCreatesPlayersWithTheGivenIdAndDeclaresTheDocument() {
        BeeSwarmPlayerFactory factory = new BeeSwarmPlayerFactory();

        assertEquals(BeeSwarmPlayerDocument.class, factory.getDocumentClass());
        assertEquals(ID, factory.createPlayer(ID).getId());
    }

    /**
     * The persistence layer is wired from {@code getDocumentClass()} but the document a save
     * actually carries comes from {@link BeeSwarmPlayer#toDocument()}. If those two ever disagree
     * the collection is annotated with a class the repository cannot instantiate.
     */
    @Test
    void theDocumentAPlayerProducesIsTheOneTheFactoryDeclares() {
        BeeSwarmPlayer player = new BeeSwarmPlayer(ID);

        assertEquals(new BeeSwarmPlayerFactory().getDocumentClass(), player.toDocument().getClass());
    }

}
