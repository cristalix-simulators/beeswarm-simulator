package org.matswuuu.item.shopitem.tool;

import dev.matswuuu.modtransfer.AdvancedModTransfer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.item.shopitem.UserEquipShopItemEvent;
import org.matswuuu.user.data.Equipment;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipToolListener implements Listener {

    @EventHandler
    public void onPlayerEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof Tool tool)) return;

        var user = event.getGamePlayer();
        var player = user.getPlayer();

        user.getEquipment().put(Equipment.TOOL, tool);

        var inventory = player.getInventory();
        var itemStack = tool.getTexture();

        for (int i = 0; i < 9; i++)
            inventory.setItem(i, itemStack);
    }

}
