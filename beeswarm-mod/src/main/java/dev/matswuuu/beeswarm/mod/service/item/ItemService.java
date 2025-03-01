package dev.matswuuu.beeswarm.mod.service.item;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.event.item.AddItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.RemoveItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.UpdateItemEvent;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemService implements Manager {

    Map<String, AbstractItem> itemMap = new HashMap<>();

    public void addItem(AbstractItem item) {
        itemMap.put(item.getName(), item);
        new AddItemEvent(item).call();
    }

    public void removeItem(String itemName) {
        val item = itemMap.remove(itemName);
        if (item != null) new RemoveItemEvent(item).call();
    }

    public void updateItem(String itemName, long amount) {
        val item = itemMap.get(itemName);
        item.setAmount(amount);
        new UpdateItemEvent(item).call();
    }

    public AbstractItem getItem(String itemName) {
        return itemMap.get(itemName);
    }

    public List<InventoryItem> getItems(InventoryItem.Category... categories) {
        val types = Arrays.asList(categories);

        List<InventoryItem> items;
        if (types.contains(InventoryItem.Category.ALL)) {
            items = itemMap.values().stream()
                    .filter(i -> i instanceof InventoryItem)
                    .map(i -> (InventoryItem) i)
                    .collect(Collectors.toList());
        } else {
            items = itemMap.values().stream()
                    .filter(i -> {
                        if (!(i instanceof InventoryItem)) return false;

                        val inventoryItem = (InventoryItem) i;
                        return types.contains(inventoryItem.getCategory());
                    })
                    .map(i -> (InventoryItem) i)
                    .collect(Collectors.toList());
        }

        val comparator = Comparator.comparing(InventoryItem::getCategory)
                .thenComparing(AbstractItem::getName);
        items.sort(comparator);

        return items;
    }

}
