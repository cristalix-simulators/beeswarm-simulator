package dev.matswuuu.beeswarm.listener.amulet.equip;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeAmuletEventListener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        for (var amulet : gamePlayer.getAmulets().values()) {
            new StativeEquippedEvent(gamePlayer, amulet).callEvent();
            ModTransferManager.get().send(ModTransferChannel.AMULET_EQUIP, gamePlayer, amulet);
        }
    }

}
