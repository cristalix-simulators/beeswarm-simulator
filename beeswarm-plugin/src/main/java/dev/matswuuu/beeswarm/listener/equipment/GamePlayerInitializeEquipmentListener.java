package dev.matswuuu.beeswarm.listener.equipment;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeEquipmentListener {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var equipment = gamePlayer.getEquipment();

        for (var item : equipment.values()) {
            new StativeEquippedEvent<>(gamePlayer, item).callEvent();
        }

        var itemNames = equipment.values().stream()
                .map(AbstractItem::getName)
                .toList();
        ModTransferManager.get().send(MessageChannel.ITEM_EQUIPMENT_UPDATE, gamePlayer, itemNames);
    }

}
