package org.matswuuu.inventory;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.notification.NotificationManager;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryManager implements InitializableManager {

    Map<String, InventoryItem> itemMap = new HashMap<>();
    InventoryScreen inventoryScreen = new InventoryScreen();
    NotificationManager notificationManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:add_item", this::addItem);
        AdvancedModTransfer.registerChannel("bss:add_items", this::addItems);
        AdvancedModTransfer.registerChannel("bss:remove_item", this::removeItem);
        AdvancedModTransfer.registerChannel("bss:update_item", this::updateItem);
    }

    private void addItem(AdvancedModTransfer data) {
        val name = data.readString();
        val item = new InventoryItem(
                name,
                data.readInt(),
                data.readString(),
                data.readString(),
                InventoryItem.Type.getType(data.readString()),
                data.readBoolean(),
                data.readBoolean(),
                data.readInt(),
                false
        );

        itemMap.put(name, item);
    }

    private void removeItem(AdvancedModTransfer data) {
        val name = data.readString();

        itemMap.remove(name);
    }

    private void updateItem(AdvancedModTransfer data) {
        val name = data.readString();
        val amount = data.readInt();

        itemMap.get(name).setAmount(amount);
    }

    private void addItems(AdvancedModTransfer data) {
        while (data.isReadable())
            addItem(data);
    }

    public void openInventory() {
        val items = getItems(InventoryItem.Type.values());

        inventoryScreen.open(items, notificationManager.getNotifications());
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
