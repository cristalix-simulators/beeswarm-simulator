package dev.matswuuu.beeswarm.hive.info;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.wada.npc.interaction.PlayerRightClickNpcEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerRightClickNpcHiveInfoEventListener {

    HiveInfoOpenCommand openCommand;

    @GenericEventHandler
    public void onEvent(PlayerRightClickNpcEvent event) {
        var npc = event.getNpc();
        if (!npc.hasMetadata("hive-info")) return;

        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        openCommand.open(gamePlayer);
    }

}
