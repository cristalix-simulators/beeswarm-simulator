package dev.matswuuu.beeswarm.mod.item;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.event.item.AddItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.RemoveItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.UpdateItemEvent;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemManager implements Manager {

    Map<String, InventoryItem> itemMap = new HashMap<>();

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.ITEM_ADD,
                InventoryItem.class, this::addItem
        );
        modTransferManager.registerContextChannel(
                ModTransferChannel.ITEMS_ADD,
                this::addItems
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ITEM_REMOVE,
                String.class, this::removeItem
        );
        modTransferManager.registerChannel(
                ModTransferChannel.ITEM_UPDATE,
                this::updateItem
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new InventoryItemReader());
    }

    private void addItem(InventoryItem item) {
        itemMap.put(item.getName(), item);
        new AddItemEvent(item).call();
    }

    private void addItems(ByteBufHandlerService service,
                          AdvancedByteBuf data) {
        while (data.isReadable())
            addItem(service.read(data, InventoryItem.class));
    }

    private void removeItem(String itemName) {
        val item = itemMap.remove(itemName);
        if (item != null) new RemoveItemEvent(item).call();
    }

    private void updateItem(AdvancedByteBuf data) {
        val itemName = data.readString();
        val amount = data.readLong();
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
