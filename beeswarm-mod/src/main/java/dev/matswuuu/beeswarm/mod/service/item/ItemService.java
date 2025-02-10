package dev.matswuuu.beeswarm.mod.service.item;

import dev.matswuuu.beeswarm.mod.event.item.AddItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.RemoveItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.UpdateItemEvent;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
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

    Map<String, InventoryItem> itemMap = new HashMap<>();

    public void addItem(InventoryItem item) {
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

    public InventoryItem getItem(String itemName) {
        return itemMap.get(itemName);
    }

    public List<InventoryItem> getItems(InventoryItem.Type... type) {
        val types = Arrays.asList(type);
        val sortedItems = itemMap.values().stream()
                .filter(i -> types.contains(i.getType()))
                .collect(Collectors.toList());
        val comparator = Comparator.comparing(o -> ((InventoryItem) o).getClassName())
                .thenComparing(o -> ((InventoryItem) o).getName());
        sortedItems.sort(comparator);

        return sortedItems;
    }

}
