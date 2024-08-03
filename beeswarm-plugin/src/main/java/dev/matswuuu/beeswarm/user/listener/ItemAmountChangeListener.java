package dev.matswuuu.beeswarm.user.listener;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ItemAmountChangeListener implements Listener {

    ItemService itemService;

    @GenericEventHandler(inheritedEvents = true, priority = EventPriority.MONITOR)
    public void onItemAmountChange(ItemAmountChangeEvent<?> event) {
        var amount = event.getAmount();
        if (amount == 0) return;

        var user = event.getGamePlayer();
        var item = event.getItem();
        var items = user.getItems();
        var contained = items.containsKey(item);

        var itemAmount = items.merge(item, amount, Long::sum);
        if (itemAmount <= 0) items.remove(item);

        if (item instanceof InventoryItem) {
            if (itemAmount <= 0)
                ModTransferManager.get().send("bss:remove_item", user, item.getName());
            else if (!contained)
                ModTransferManager.get().send("bss:add_item", user,
                        itemService.getIndex(item),
                        item.getName(),
                        item.getLocalizedName(),
                        item.getInventoryLocalizedName(),
                        item.getDescription(),
                        item.getCharacteristics(),
                        item.getClass().getSimpleName(),
                        item instanceof UsableItem,
                        item instanceof RepeatableUsableItem,
                        items.get(item)
                );
            else
                ModTransferManager.get().send("bss:update_item", user, item.getName(), itemAmount);
        }
    }

}
