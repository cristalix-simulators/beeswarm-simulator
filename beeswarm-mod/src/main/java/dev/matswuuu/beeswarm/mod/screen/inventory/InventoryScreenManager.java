package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.mod.event.item.AddItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.UpdateItemEvent;
import dev.matswuuu.beeswarm.mod.event.item.RemoveItemEvent;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(0, Keyboard.KEY_E, "beeswarm.bind.inventory-screen", "inventory");

    InventoryScreen inventoryScreen = new InventoryScreen(getKey());
    @AutowiredBean
    ItemService itemService;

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
        return itemService.getItems(InventoryItem.Type.values());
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
