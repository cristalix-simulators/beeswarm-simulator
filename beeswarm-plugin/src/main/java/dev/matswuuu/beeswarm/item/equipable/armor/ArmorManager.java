package dev.matswuuu.beeswarm.item.equipable.armor;

import dev.matswuuu.beeswarm.data.item.equipable.ArmorItem;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.springframework.stereotype.Component;

@Component
public class ArmorManager {

    @GenericEventHandler
    public void onUserEquipShopItem(StativeEquippedEvent<ArmorItem> event) {
        var gamePlayer = event.getGamePlayer();
        var armorItem = event.getStative();
        var equipment = gamePlayer.getPlayer().getEquipment();

        var itemStack = Utils.getTexturedItemStack(armorItem.getName());
        itemStack.setUnbreakable(true);
        itemStack.setType(Material.byId.get(armorItem.getItemId()));
        itemStack.addItemFlags(ItemFlag.values());

        switch (armorItem.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }
    }

}
