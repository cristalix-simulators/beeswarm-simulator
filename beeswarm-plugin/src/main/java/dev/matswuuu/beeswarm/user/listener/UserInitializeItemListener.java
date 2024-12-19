package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.service.description.DescriptionServiceDispatcher;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import jdk.jfr.Frequency;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UserInitializeItemListener {

    DescriptionServiceDispatcher descriptionServiceDispatcher;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        var args = new Object[0];
        for (var item : items.values()) {
            if (item instanceof InventoryItem) {
                var itemName = item.getName();
                args = ArrayUtils.addAll(args,
                        itemName,
                        item.getLocalizedName(),
                        item.getInventoryLocalizedName(),
                        item.getDescription(),
                        descriptionServiceDispatcher.getListDescription(itemName),
                        item.getClass().getSimpleName(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        item.getAmount());
            }
        }

        ModTransferManager.get().send(ModTransferChannel.ITEMS_ADD, user, args);
    }

}
