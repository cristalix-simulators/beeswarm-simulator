package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.player.persistence.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;

import java.util.UUID;

/**
 * Tells the platform which document class to load a player from and how to build a blank one.
 *
 * <p>{@code getDocumentClass()} is what the persistence layer binds the collection to; it and
 * {@link BeeSwarmPlayer#toDocument()} must name the same class or the repository cannot read back
 * what it wrote.
 */
public class BeeSwarmPlayerFactory extends SimulatorPlayerFactory<BeeSwarmPlayer> {

    @Override
    public Class<? extends SimulatorPlayerDocument<BeeSwarmPlayer>> getDocumentClass() {
        return BeeSwarmPlayerDocument.class;
    }

    @Override
    public BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

}
