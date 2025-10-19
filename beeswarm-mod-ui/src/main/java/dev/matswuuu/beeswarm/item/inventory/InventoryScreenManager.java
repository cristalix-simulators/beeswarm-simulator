package dev.matswuuu.beeswarm.item.inventory;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import gg.cristalix.enginex.Enginex;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager {

    @Getter
    InventoryMenu inventoryMenu = new InventoryMenu();
//    ItemService itemService;

    @Override
    public void initialize() {
//        Enginex.getTimerManager().every(1, self -> {
//            val current = System.currentTimeMillis();
//            for (val item : itemService.getItemMap().values()) {
//                if (!(item instanceof RepeatableItem)) continue;
//
//                val repeatableItem = (RepeatableItem) item;
//                if (!repeatableItem.isEnabled()) continue;
//
//                if (current > repeatableItem.getNextUse()) {
//                    CommandUtils.sendCommand("item use", item.getName());
//                    repeatableItem.setNextUse(current + repeatableItem.getUsagePeriod());
//                }
//            }
//        });
    }

    @Override
    public void registerEvents(EventManager eventManager) {
        Enginex.registerEvent(ScreenDisplay.class, event -> {
            if (event.getScreen() instanceof InventorySurvivalScreen &&
                    !Enginex.getPlayer().isCreative()) {
                CommandUtils.sendCommand("inventory");
                event.setCancelled(true);
            }
        });
    }

}
