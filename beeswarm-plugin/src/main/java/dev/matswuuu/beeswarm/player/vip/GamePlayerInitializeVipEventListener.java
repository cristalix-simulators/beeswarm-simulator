package dev.matswuuu.beeswarm.player.vip;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeVipEventListener {

    @GenericEventHandler
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        ModTransferManager.get().send(MessageChannel.VIP_UNTIL, gamePlayer, gamePlayer.getVipUntil());
    }

}
