package dev.matswuuu.beeswarm.item.equipable;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeEquipmentListener {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var equipment = gamePlayer.getEquipment();
        var items = gamePlayer.getItems();
        for (var itemName : equipment.values()) {
            var item = (EquipableItem) items.get(itemName);
            new StativeEquippedEvent<>(gamePlayer, item).callEvent();
        }
    }

}
