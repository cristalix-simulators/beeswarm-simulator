package dev.matswuuu.beeswarm.listener.equipment;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.mod.ModLoadedEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.bukkit.event.EventPriority;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeEquipmentListener {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        var gamePlayer = event.getGamePlayer();
        var equipment = gamePlayer.getEquipment();

        for (var item : equipment.values()) {
            new UserEquipShopItemEvent<>(gamePlayer, item).callEvent();
        }

        var itemNames = equipment.values().stream()
                .map(AbstractItem::getName)
                .toList();
        ModTransferManager.get().send(ModTransferChannel.ITEM_EQUIPMENT_UPDATE, gamePlayer, itemNames);
    }

}
