package dev.matswuuu.beeswarm.item.eqipable.armor;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class ArmorManager {

    @GenericEventHandler
    public void onUserEquipShopItem(StativeEquippedEvent<ArmorItem> event) {
        var gamePlayer = event.getGamePlayer();
        var armorItem = event.getStative();
        var equipment = gamePlayer.getPlayer().getEquipment();
        var itemStack = armorItem.getItemStack();

        switch (armorItem.getPart()) {
            case HAT -> equipment.setHelmet(itemStack);
            case BAG -> equipment.setChestplate(itemStack);
            case BELT -> equipment.setLeggings(itemStack);
            case BOOTS -> equipment.setBoots(itemStack);
        }
    }

}
