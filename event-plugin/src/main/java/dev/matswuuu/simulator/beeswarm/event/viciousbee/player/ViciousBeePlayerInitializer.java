package dev.matswuuu.simulator.beeswarm.event.viciousbee.player;

import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeePlayerMetadata;
import dev.matswuuu.simulator.event.EventPlayerMetadata;
import dev.matswuuu.simulator.event.player.EventPlayerInitializer;
import dev.matswuuu.simulator.event.world.EventWorldService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ViciousBeePlayerInitializer extends EventPlayerInitializer<ViciousBeePlayer> {

    public ViciousBeePlayerInitializer(EventWorldService worldService,
                                       VisualObjectService visualObjectService) {
        super("BeeSwarm Simulator", worldService, visualObjectService);
    }

    @Override
    public ViciousBeePlayer createPlayer(UUID playerId) {
        return new ViciousBeePlayer(playerId);
    }

    @Override
    public EventPlayerMetadata getPlayerMetadata(Player player) {
        ViciousBeePlayerMetadata playerMetadata = new ViciousBeePlayerMetadata();
        playerMetadata.setBaseFrom(player);
        return playerMetadata;
    }

}
