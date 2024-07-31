package dev.matswuuu.beeswarm.screen.inventory;

import dev.matswuuu.beeswarm.event.item.ItemAddEvent;
import dev.matswuuu.beeswarm.event.item.ItemUpdateEvent;
import dev.matswuuu.beeswarm.event.item.ItemRemoveEvent;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager, HotBarBind {

    InventoryScreen inventoryScreen = new InventoryScreen();
    ItemManager itemManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(ItemAddEvent.class, event ->
                inventoryScreen.addItem(event.getItem()));
        eventManager.registerEventHandler(ItemRemoveEvent.class, event ->
                inventoryScreen.removeItem(event.getItem().getName()));
        eventManager.registerEventHandler(ItemUpdateEvent.class, event ->
                inventoryScreen.updateItem(event.getItem()));

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            onPress();
            event.setCancelled(true);
        });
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
        inventoryScreen.open(itemManager.getItems(InventoryItem.Type.values()));
    }

}
