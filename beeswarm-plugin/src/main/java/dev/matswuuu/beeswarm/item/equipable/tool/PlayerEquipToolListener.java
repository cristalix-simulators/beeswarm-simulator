package dev.matswuuu.beeswarm.item.equipable.tool;

import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipToolListener {

    @GenericEventHandler
    public void onEvent(StativeEquippedEvent<Tool> event) {
        var inventory = event.getPlayer().getInventory();

        var itemStack = Utils.getTexturedItemStack(event.getStative().getName());
        itemStack.setUnbreakable(true);
        itemStack.setType(Material.byId.get(EquipmentKey.TOOL.getId()));
        itemStack.addItemFlags(ItemFlag.values());

        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, itemStack);
        }
    }

}
