package dev.matswuuu.beeswarm.item.equipable;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class UserEquipShopItemListener {

    @GenericEventHandler(priority = EventPriority.LOWEST)
    public void onUserEquipShopItem(StativeEquippedEvent<EquipableItem> event) {
        var gamePlayer = event.getGamePlayer();
        var equipableItem = event.getStative();
        var part = equipableItem.getPart();

        var previous = gamePlayer.setEquipment(part, equipableItem);
        if (!equipableItem.equals(previous) && previous != null) {
            new StativeUnequippedEvent<>(gamePlayer, previous).callEvent();
        }
    }

}
