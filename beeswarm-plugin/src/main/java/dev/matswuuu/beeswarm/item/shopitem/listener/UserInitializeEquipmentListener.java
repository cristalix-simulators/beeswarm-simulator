package dev.matswuuu.beeswarm.item.shopitem.listener;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeEquipmentListener implements Listener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var item : user.getEquipment().values())
            new UserEquipShopItemEvent<>(user, item).callEvent();
    }

}
