package dev.matswuuu.beeswarm.world.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.world.BeeSwarmWorldService;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerChangedWorldEventListener
        implements BukkitEventListener<PlayerChangedWorldEvent> {

    BeeSwarmWorldService beeSwarmWorldService;

    @Override
    public EventPriority getPriority() {
        return EventPriority.LOWEST;
    }

    @Override
    public void onEvent(PlayerChangedWorldEvent event) {
        var player = event.getPlayer();
        var playerWorld = player.getWorld();
        var beeSwarmWorld = beeSwarmWorldService.getBeeSwarmWorld(playerWorld);
        ModTransferManager.get().send(MessageChannel.CHANGE_WORLD, player, beeSwarmWorld.getMapName());
    }

}
