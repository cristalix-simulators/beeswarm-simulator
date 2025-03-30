package dev.matswuuu.beeswarm.item.shopitem;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserEquipShopItemListener {

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void onUserEquipShopItem(StativeEquippedEvent<EquipableItem> event) {
        var gamePlayer = event.getGamePlayer();
        var equipableItem = event.getStative();
        var part = equipableItem.getPart();

        ModTransferManager.get().send(MessageChannel.ITEM_EQUIPMENT_UPDATE, gamePlayer,
                List.of(equipableItem.getName()));
        var previous = gamePlayer.getEquipment().put(part, equipableItem);
        if (previous != null && !equipableItem.equals(previous)) {
            new StativeUnequippedEvent(gamePlayer, previous).callEvent();
        }
    }

}
