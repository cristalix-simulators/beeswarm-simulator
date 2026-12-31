package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.player.persistent.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.player.SimulatorPlayerFactory;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;

import java.util.UUID;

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
