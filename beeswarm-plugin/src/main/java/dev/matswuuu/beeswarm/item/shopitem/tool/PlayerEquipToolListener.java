package dev.matswuuu.beeswarm.item.shopitem.tool;

import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipToolListener implements Listener {

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<Tool> event) {
        var inventory = event.getPlayer().getInventory();
        var itemStack = event.getCurrentItem().getTexture();
        for (int i = 0; i < 9; i++)
            inventory.setItem(i, itemStack);
    }

}
