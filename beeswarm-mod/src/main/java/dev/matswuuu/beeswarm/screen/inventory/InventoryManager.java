package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryManager implements Manager, HotBarBind {

    Map<String, InventoryItem> itemMap = new HashMap<>();
    InventoryScreen inventoryScreen = new InventoryScreen();

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            onPress();
            event.setCancelled(true);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:add_item", InventoryItem.class, this::addItem);
        modTransferManager.registerContextChannel("bss:add_items", this::addItems);
        modTransferManager.registerChannel("bss:remove_item", String.class, itemMap::remove);
        modTransferManager.registerChannel("bss:update_item", this::updateItem);
    }

    private void addItem(InventoryItem item) {
        itemMap.put(item.getName(), item);
    }

    private void addItems(ByteBufHandlerService service,
                          AdvancedByteBuf data) {
        while (data.isReadable())
            addItem(service.read(data, InventoryItem.class));
    }

    private void updateItem(AdvancedByteBuf data) {
        val name = data.readString();
        val amount = data.readInt();
        itemMap.get(name).setAmount(amount);
    }

    public List<InventoryItem> getItems(InventoryItem.Type... type) {
        val types = Arrays.asList(type);
        val sortedItems = itemMap.values().stream()
                .filter(i -> types.contains(i.getType()))
                .collect(Collectors.toList());
        val comparator = Comparator.comparing(o -> ((InventoryItem) o).getIndex());
        sortedItems.sort(comparator);

        return sortedItems;
    }

    @Override
    public HotBarBindElement getElement() {
        return new HotBarBindElement(0, "E", "inventory");
    }

    @Override
    public int getKey() {
        return inventoryScreen.getKey();
    }

    @Override
    public void onPress() {
        val items = getItems(InventoryItem.Type.values());
        inventoryScreen.open(items);
    }

}
