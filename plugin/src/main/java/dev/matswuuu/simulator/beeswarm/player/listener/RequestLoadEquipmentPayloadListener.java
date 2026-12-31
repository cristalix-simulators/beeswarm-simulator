package dev.matswuuu.simulator.beeswarm.player.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.inventory.InventoryMenu;
import dev.matswuuu.simulator.player.inventory.RequestLoadItemsPayload;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.function.Predicate;

/**
 * Serves the equipment page. The request filter is an {@link EquipmentType} name, or {@code null}
 * for every piece of equipment.
 */
@Slf4j
public class RequestLoadEquipmentPayloadListener implements PayloadListener<RequestLoadItemsPayload> {

    private final InventoryMenu inventoryMenu;

    public RequestLoadEquipmentPayloadListener(InventoryMenu inventoryMenu) {
        this.inventoryMenu = inventoryMenu;
    }

    @Override
    public @NotNull String getChannel() {
        return "sim:inv-items-req";
    }

    @Override
    public void onMessage(@NotNull Player player, @NonNull RequestLoadItemsPayload payload) {
        if (!BeeSwarmInventorySections.EQUIPMENT.equals(payload.getPageId())) return;
        SimulatorPlayer simulatorPlayer = player.getBungeePlayer();
        String filter = payload.getFilter();
        inventoryMenu.loadItems(
                simulatorPlayer,
                BeeSwarmInventorySections.EQUIPMENT,
                -1,
                payload.getOffset(),
                payload.getSortSettings(),
                filter,
                toPredicate(filter)
        );
    }

    private Predicate<GameObject> toPredicate(String filter) {
        if (filter == null) return _ -> true;
        EquipmentType type = EquipmentType.valueOf(filter);
        return item -> item instanceof Equipment equipment && equipment.getEquipmentType() == type;
    }

}
