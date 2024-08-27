package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class UserInitializeItemListener implements Listener {

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        var objects = new Object[0];
        for (var item : items.values()) {
            if (item instanceof InventoryItem) {
                objects = ArrayUtils.addAll(objects,
                        item.getName(),
                        item.getLocalizedName(),
                        item.getInventoryLocalizedName(),
                        item.getDescription(),
                        item.getCharacteristics(),
                        item.getClass().getSimpleName(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        item.getAmount());
            }
        }

        ModTransferManager.get().send(ModTransferChannel.ITEMS_ADD, user, objects);
    }

}
