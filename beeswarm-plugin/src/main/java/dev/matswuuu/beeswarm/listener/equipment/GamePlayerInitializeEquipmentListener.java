package dev.matswuuu.beeswarm.listener.equipment;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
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

    @Order
    @EventListener
    public void onGamePlayerInitialize(ModLoadedEvent event) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var equipment = gamePlayer.getEquipment();

        for (var item : equipment.values()) {
            new UserEquipShopItemEvent<>(gamePlayer, item).callEvent();
        }

        ModTransferManager.get().send(ModTransferChannel.ITEM_EQUIPMENT_UPDATE, gamePlayer, equipment.keySet());
    }

}
