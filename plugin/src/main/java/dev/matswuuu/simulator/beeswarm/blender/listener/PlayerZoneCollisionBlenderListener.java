package dev.matswuuu.simulator.beeswarm.blender.listener;

import dev.matswuuu.simulator.beeswarm.blender.BlenderMenu;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.common.world.holder.MetadataHolder;
import gg.cristalix.wada.component.zone.event.PlayerZoneCollisionEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Opens the blender menu when a player walks into a Wada zone whose metadata has
 * {@code blender: true}.
 */
public class PlayerZoneCollisionBlenderListener implements Listener {

    public static final String METADATA_KEY = "blender";

    private final BlenderMenu blenderMenu;

    public PlayerZoneCollisionBlenderListener(BlenderMenu blenderMenu) {
        this.blenderMenu = blenderMenu;
    }

    public static boolean isBlenderZone(MetadataHolder zone) {
        return zone.hasMetadata(METADATA_KEY) && zone.getBoolean(METADATA_KEY);
    }

    @EventHandler
    public void onZoneCollision(PlayerZoneCollisionEvent event) {
        if (event.getState() != CollisionState.JOIN) return;
        if (!isBlenderZone(event.getZone())) return;

        BeeSwarmPlayer simulatorPlayer = event.getPlayer().getBungeePlayer();
        blenderMenu.open(simulatorPlayer);
    }

}
