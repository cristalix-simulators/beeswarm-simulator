package dev.matswuuu.beeswarm.listener.hide;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.service.hide.HideAreaService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerJoinHideListener {

    HideAreaService hideService;

    @GenericEventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        ModTransferManager.get().send(
                ModTransferChannel.HIDE_AREAS_LOAD, event.getPlayer(), hideService.getAreas());
    }

}
