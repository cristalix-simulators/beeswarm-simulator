package dev.matswuuu.simulator.beeswarm.instantconverter.listener;

import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterMenu;
import dev.matswuuu.simulator.beeswarm.instantconverter.InstantConverterService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.common.world.collision.data.CollisionState;
import gg.cristalix.wada.component.zone.event.PlayerZoneCollisionEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Opens the instant converter menu when a player walks into a Wada zone whose metadata has
 * {@code instant-converter: true}.
 */
public class PlayerZoneCollisionInstantConverterListener implements Listener {

    private final InstantConverterMenu instantConverterMenu;

    public PlayerZoneCollisionInstantConverterListener(InstantConverterMenu instantConverterMenu) {
        this.instantConverterMenu = instantConverterMenu;
    }

    @EventHandler
    public void onZoneCollision(PlayerZoneCollisionEvent event) {
        if (event.getState() != CollisionState.JOIN) return;
        if (!InstantConverterService.isConverterZone(event.getZone())) return;

        BeeSwarmPlayer simulatorPlayer = event.getPlayer().getBungeePlayer();
        instantConverterMenu.open(simulatorPlayer, null);
    }

}
