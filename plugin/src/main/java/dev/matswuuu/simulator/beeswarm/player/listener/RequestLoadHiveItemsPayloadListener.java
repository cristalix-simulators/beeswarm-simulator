package dev.matswuuu.simulator.beeswarm.player.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.inventory.InventoryMenu;
import dev.matswuuu.simulator.player.inventory.RequestLoadItemsPayload;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public class RequestLoadHiveItemsPayloadListener implements PayloadListener<RequestLoadItemsPayload> {

    private final InventoryMenu inventoryMenu;

    public RequestLoadHiveItemsPayloadListener(InventoryMenu inventoryMenu) {
        this.inventoryMenu = inventoryMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return "sim:inv-items-req";
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull RequestLoadItemsPayload payload) {
        if (!BeeSwarmInventorySections.HIVE_ITEMS.equals(payload.getPageId())) return;
        SimulatorPlayer simulatorPlayer = player.getBungeePlayer();
        inventoryMenu.loadItems(
                simulatorPlayer,
                BeeSwarmInventorySections.HIVE_ITEMS,
                -1,
                payload.getOffset(),
                payload.getSortSettings()
        );
    }

}
