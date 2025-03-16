package dev.matswuuu.beeswarm.listener.hive.info;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.sprukkit.library.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerRightClickNpcHiveInfoEventListener {

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata("hive-info")) return;

        var player = event.getPlayer();
        ModTransferManager.get().send(ModTransferChannel.HIVE_INFO_SCREEN_OPEN, player);
    }

}
