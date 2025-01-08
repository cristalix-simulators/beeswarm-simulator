package dev.matswuuu.beeswarm.listener.queue;

import dev.matswuuu.beeswarm.utils.BSSConstants;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.queue.event.PlayerJoinFromQueueEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinFromQueueEventListener {

    GameWorldService gameWorldService;

    @GenericEventHandler
    public void onEvent(PlayerJoinFromQueueEvent event) {
        var transferData = event.getTransferData();
        if (transferData.containsKey(BSSConstants.LOCATION_KEY)) {
            var locationKey = transferData.get(BSSConstants.LOCATION_KEY);
            var location = gameWorldService.locationFromUniqueKey(locationKey);
            var player = event.getPlayer();
            player.teleport(location);
        }
    }

}
