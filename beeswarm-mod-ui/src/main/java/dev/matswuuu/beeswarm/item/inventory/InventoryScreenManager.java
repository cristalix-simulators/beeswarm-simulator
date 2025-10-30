package dev.matswuuu.beeswarm.item.inventory;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.payload.item.UseItemsPayload;
import dev.matswuuu.beeswarm.settings.ConfigurationService;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.message.MessageService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.gui.ScreenDisplay;
import dev.xdark.clientapi.gui.ingame.InventorySurvivalScreen;
import gg.cristalix.enginex.Enginex;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryScreenManager implements Manager {

    @Getter
    InventoryMenu inventoryMenu = new InventoryMenu();
    ConfigurationService configurationService;

    @Override
    public void initialize() {
        Enginex.getTimerManager().every(1, self -> {
            val json = configurationService.getJson().getAsJsonObject("autoUsage");
            if (json == null) return;

            val itemMap = new HashMap<String, Integer>();

            val current = System.currentTimeMillis();
            for (val e : json.entrySet()) {
                val j = e.getValue().getAsJsonObject();
                val enabled = j.get("enabled").getAsBoolean();
                if (!enabled) continue;

                var next = 0L;
                if (j.has("next")) next = j.get("next").getAsLong();

                if (current >= next) {
                    val itemName = e.getKey();
                    val amount = j.get("amount").getAsInt();
                    val period = j.get("period").getAsLong();
                    j.addProperty("next", current + period);

                    itemMap.put(itemName, amount);
                }
            }

            if (!itemMap.isEmpty()) {
                val payload = new UseItemsPayload(itemMap);
                MessageService.get().sendJson(MessageChannel.USE_ITEMS, payload);
            }
        });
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
