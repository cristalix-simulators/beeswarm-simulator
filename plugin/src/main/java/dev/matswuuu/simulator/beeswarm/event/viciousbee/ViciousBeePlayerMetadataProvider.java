package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.beeswarm.event.EventSwarmBee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.event.EventPlayerMetadata;
import dev.matswuuu.simulator.event.EventPlayerMetadataProvider;

import java.util.Map;

/**
 * Takes the player's swarm along to the vicious bee event: every hive slot holding a bee, ordered by
 * slot id, as the swarm itself orders them.
 */
public class ViciousBeePlayerMetadataProvider implements EventPlayerMetadataProvider<BeeSwarmPlayer> {

    @Override
    public EventPlayerMetadata getMetadata(BeeSwarmPlayer simulatorPlayer) {
        ViciousBeePlayerMetadata metadata = new ViciousBeePlayerMetadata();
        metadata.setBees(simulatorPlayer.getHiveSlots().entrySet().stream()
                .filter(entry -> entry.getValue().getBee() != null)
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> EventSwarmBee.from(entry.getKey(), entry.getValue().getBee()))
                .toList());
        return metadata;
    }

}
