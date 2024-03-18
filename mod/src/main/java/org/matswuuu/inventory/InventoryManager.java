package org.matswuuu.inventory;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryManager {
    Map<String, InventoryItem> itemMap = new HashMap<>();
    InventoryScreen inventoryScreen = new InventoryScreen(this);

    public InventoryManager() {
        ModTransfer.registerChannel("bss:add_item", this::addItem);
        ModTransfer.registerChannel("bss:remove_item", this::removeItem);
        ModTransfer.registerChannel("bss:update_item", this::updateItem);
        ModTransfer.registerChannel("bss:add_items", this::addItems);
    }

    private void addItem(ModTransfer data) {
        val name = data.readString();
        val item = new InventoryItem(
                name,
                data.readInt(),
                data.readString(),
                data.readString(),
                InventoryItem.Type.getType(data.readString()),
                data.readInt()
        );

        itemMap.put(name, item);
    }

    private void removeItem(ModTransfer data) {
        val name = data.readString();

        itemMap.remove(name);
    }

    private void updateItem(ModTransfer data) {
        val name = data.readString();
        val amount = data.readInt();

        itemMap.get(name).setAmount(amount);
    }

    private void addItems(ModTransfer data) {
        while (data.isReadable())
            addItem(data);
    }

    public void openInventory() {
        inventoryScreen.open();
    }

    public List<InventoryItem> getItems(InventoryItem.Type... type) {
        val types = Arrays.asList(type);
        val values = itemMap.values();

        val sortedItems = values.stream()
                .filter(i -> types.contains(i.getType()))
                .collect(Collectors.toList());
        val comparator = Comparator.comparing(o -> ((InventoryItem) o).getIndex());
        sortedItems.sort(comparator);

        return sortedItems;
    }
}
