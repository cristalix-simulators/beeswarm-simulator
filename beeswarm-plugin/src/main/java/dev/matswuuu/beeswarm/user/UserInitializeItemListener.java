package dev.matswuuu.beeswarm.user;

import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserInitializeItemListener implements Listener {

    ItemService itemService;

    @EventHandler
    public void onGamePlayerInitialize(GamePlayerInitializeEvent<User> event) {
        var user = event.getGamePlayer();
//
//        var items = user.getItems();
//        var outData = new AdvancedModTransfer();
//
//        for (var e : items.entrySet()) {
//            var item = e.getKey();
//            if (item instanceof InventoryItem)
//                outData.writeString(item.getName())
//                        .writeInt(itemService.getIndex(item))
//                        .writeString(item.getLocalizedName())
//                        .writeString(item.getDescription())
//                        .writeString(item.getClass().getSimpleName())
//                        .writeBoolean(item instanceof UsableItem)
//                        .writeBoolean(item instanceof RepeatableUsableItem)
//                        .writeInt(items.get(item));
//        }
//
//        outData.send("bss:add_items", user);
    }

}
