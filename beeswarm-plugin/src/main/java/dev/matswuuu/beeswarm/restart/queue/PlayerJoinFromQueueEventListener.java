package dev.matswuuu.beeswarm.restart.queue;

import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.utils.BSSConstants;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.queue.event.PlayerJoinFromQueueEvent;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
import gg.cristalix.wada.Wada;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinFromQueueEventListener {

    GameWorldService gameWorldService;
    SchedulerService schedulerService;
    Wada wada;

    @GenericEventHandler
    public void onPlayerJoin(BeeSwarmModLoadedEvent event) {
        var player = event.getPlayer();
        wada.getLoadingScreenManager().remove(player);
    }

    @GenericEventHandler
    public void onEvent(PlayerJoinFromQueueEvent event) {
        var player = event.getPlayer();

        var transferData = event.getTransferData();
        if (transferData.containsKey(BSSConstants.LOCATION_KEY)) {
            var locationKey = transferData.get(BSSConstants.LOCATION_KEY);
            var location = gameWorldService.locationFromUniqueKey(locationKey);
            schedulerService.runTaskLater(() -> player.teleport(location), 60);
        }
    }

}
