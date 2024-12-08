package dev.matswuuu.beeswarm.queue.listener.player;

import dev.matswuuu.beeswarm.queue.TransferManager;
import dev.matswuuu.beeswarm.queue.service.ArmorStandService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinListener {

    ArmorStandService armorStandService;
    TransferManager transferManager;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        armorStandService.add(player);
        transferManager.defaultJoin(player);
    }

}
