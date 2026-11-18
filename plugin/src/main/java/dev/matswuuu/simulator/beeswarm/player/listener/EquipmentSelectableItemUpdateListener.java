package dev.matswuuu.simulator.beeswarm.player.listener;

import dev.matswuuu.message.PayloadListener;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmInventorySections;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.inventory.SelectableItemUpdatePayload;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * Equips the equipment selected on the equipment page, replacing the piece of its type, and takes
 * off the equipment deselected there.
 */
@Slf4j
public class EquipmentSelectableItemUpdateListener implements PayloadListener<SelectableItemUpdatePayload> {

    private final EquipmentService equipmentService;

    public EquipmentSelectableItemUpdateListener(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @Override
    public @NotNull String getChannel() {
        return "sim:inv-upd-item";
    }

    @Override
    public @NotNull Class<SelectableItemUpdatePayload> getPayloadType() {
        return SelectableItemUpdatePayload.class;
    }

    @Override
    public void onMessage(@NotNull Player player, @NotNull SelectableItemUpdatePayload payload) {
        if (!BeeSwarmInventorySections.EQUIPMENT.equals(payload.getPageId())) return;
        BeeSwarmPlayer simulatorPlayer = player.getBungeePlayer();
        UUID itemId = payload.getItemId();
        Optional<Equipment> found = simulatorPlayer.getInventory().getItem(BeeSwarmInventorySections.EQUIPMENT, itemId);
        if (found.isEmpty()) {
            log.warn("Selected equipment not found. playerId={}, itemId={}", simulatorPlayer.getId(), itemId);
            return;
        }

        Equipment equipment = found.get();
        if (payload.isSelected() == equipment.isSelected()) return;
        if (payload.isSelected()) {
            equipmentService.equip(simulatorPlayer, equipment, false);
        } else {
            equipmentService.unequip(simulatorPlayer, equipment);
        }
    }

}
