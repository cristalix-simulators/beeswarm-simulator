package org.matswuuu.item.shopitem.tool;

import dev.matswuuu.util.AdvancedModTransfer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.item.UserEquipShopItemEvent;
import org.matswuuu.user.data.Equipment;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipToolListener implements Listener {

    @EventHandler
    public void onPlayerEquipShopItem(UserEquipShopItemEvent event) {
        if (!(event.getItem() instanceof Tool tool)) return;

        var user = event.getUser();
        var player = user.getPlayer();

        user.getEquipment().put(Equipment.TOOL, tool);

        var inventory = player.getInventory();
        var itemStack = tool.getTexture();

        for (int i = 0; i < 9; i++)
            inventory.setItem(i, itemStack);

        new AdvancedModTransfer()
                .writeDouble(tool.getCooldown())
                .send("bss:update_cooldown", player);
    }

}
