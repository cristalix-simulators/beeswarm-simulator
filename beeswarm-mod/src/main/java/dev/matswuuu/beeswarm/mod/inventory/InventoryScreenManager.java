package dev.matswuuu.beeswarm.mod.inventory;

import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.service.element.loading.DynamicElementService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;

import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager {

    InventoryScreen inventoryScreen = new InventoryScreen();
    ItemService itemService;
    DynamicElementService dynamicElementService;

    private void open() {
        val items = itemService.getItems(InventoryItem.Category.ALL);
        inventoryScreen.open(items);
    }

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
                if (!repeatableItem.isEnabled()) continue;

                if (current > repeatableItem.getNextUse()) {
                    CommandUtils.sendCommand("item use", item.getName());
                    repeatableItem.setNextUse(current + repeatableItem.getUsagePeriod());
                }
            }
        });

        CommandUtils.registerCommand("inventory", args -> open());
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (event.getScreen() instanceof InventorySurvivalScreen &&
                    !Enginex.getPlayer().isCreative()) {
                open();
                event.setCancelled(true);
            }
        });
    }

}
