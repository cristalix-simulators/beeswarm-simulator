package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeItemListener {

    @GenericEventHandler(priority = EventPriority.LOW)
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var items = gamePlayer.getItems();
        ModTransferManager.get().send(MessageChannel.ITEMS_ADD, gamePlayer, items.values());
    }

}
