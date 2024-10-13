package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.event.item.AddItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.UpdateItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.RemoveItemEvent;
import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.hud.bind.hotbar.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InventoryScreenManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(0, Keyboard.KEY_E, "beeswarm.bind.inventory-screen", "inventory");

    InventoryScreen inventoryScreen = new InventoryScreen(getKey());
    ItemManager itemManager = ManagerInjector.getInstance().get(ItemManager.class);

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(AddItemEvent.class, this::addItem);
        eventManager.registerEventHandler(RemoveItemEvent.class, event ->
                inventoryScreen.removeItem(event.getItem().getName()));
        eventManager.registerEventHandler(UpdateItemEvent.class, event ->
                inventoryScreen.updateItem(event.getItem()));

        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (!(event.getScreen() instanceof InventorySurvivalScreen) ||
                    Enginex.getPlayer().isCreative()) return;

            onPress();
            event.setCancelled(true);
        });
    }

    private List<InventoryItem> getSortedItems() {
        return itemManager.getItems(InventoryItem.Type.values());
    }

    private void addItem(AddItemEvent event) {
        inventoryScreen.addItem(event.getItem());
        inventoryScreen.reopen(getSortedItems());
    }

    @Override
    public void onPress() {
        inventoryScreen.open(getSortedItems());
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        HotBarBind.super.onKeyBindingChange(newKey);
        inventoryScreen.setKey(newKey);
    }

}
