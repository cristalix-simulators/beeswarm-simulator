package dev.matswuuu.beeswarm.user;

import com.google.common.collect.Lists;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.apache.commons.lang3.ArrayUtils;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.ArrayList;
import java.util.Arrays;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeItemListener implements Listener {

    ItemService itemService;

    @GenericEventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
        var items = user.getItems();

        var objects = new Object[0];
        for (var e : items.entrySet()) {
            var item = e.getKey();
            if (item instanceof InventoryItem) {
                objects = ArrayUtils.addAll(objects,
                        item.getName(),
                        itemService.getIndex(item),
                        item.getLocalizedName(),
                        item.getDescription(),
                        item.getClass().getSimpleName(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        items.get(item));
            }
        }

        ModTransferManager.get().send("bss:add_items", user, objects);
    }

}
