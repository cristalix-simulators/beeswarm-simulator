package dev.matswuuu.beeswarm.mod.screen.inventory;

import dev.matswuuu.beeswarm.Binds;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.hotbar.HotBarBind;
import dev.matswuuu.beeswarm.mod.element.hud.bind.HotBarBindElement;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;

import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import gg.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager, HotBarBind {

    @Getter
    OverlayBindElement element =
            new HotBarBindElement(0, Keyboard.KEY_E, "beeswarm.bind.inventory-screen", "inventory");

    InventoryScreen inventoryScreen = new InventoryScreen(getKey());
    ItemService itemService;
    DynamicElementService dynamicElementService;

    @Override
    public void initialize() {
        val statScroll = inventoryScreen.getStatScroll();
        dynamicElementService.addLoadingElement(statScroll);
        dynamicElementService.addUpdatingElement(statScroll);

        Enginex.getTimerManager().every(1, self -> {
            val current = System.currentTimeMillis();
            for (val item : itemService.getItemMap().values()) {
                if (!(item instanceof RepeatableItem)) continue;

                val repeatableItem = (RepeatableItem) item;
                if (current > repeatableItem.getNextUse() && repeatableItem.isEnabled()) {
                    CommandUtils.sendCommand("item use", item.getName());
                    repeatableItem.setNextUse(current + repeatableItem.getUsagePeriod());
                }
            }
        });
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (event.getScreen() instanceof InventorySurvivalScreen &&
                    !Enginex.getPlayer().isCreative()) {
                onPress();
                event.setCancelled(true);
            }
        });
    }

    @Override
    public String getId() {
        return Binds.OPEN_INVENTORY;
    }

    @Override
    public void onPress() {
        val items = itemService.getItems(InventoryItem.Category.ALL);
        inventoryScreen.open(items);
    }

    @Override
    public void onKeyBindingChange(int newKey) {
        HotBarBind.super.onKeyBindingChange(newKey);
        inventoryScreen.setKey(newKey);
    }

}
