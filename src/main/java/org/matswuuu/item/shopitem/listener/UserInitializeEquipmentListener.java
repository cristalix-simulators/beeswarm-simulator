package org.matswuuu.item.shopitem.listener;

import dev.matswuuu.event.gameplayer.GamePlayerInitializeEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.item.shopitem.UserEquipShopItemEvent;
import org.matswuuu.user.data.User;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeEquipmentListener implements Listener {

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        for (var item : user.getEquipment().values())
            new UserEquipShopItemEvent(user, item).callEvent();
    }

}
