package dev.matswuuu.simulator.beeswarm.equipment;

import dev.matswuuu.simulator.beeswarm.equipment.listener.EquipmentListener;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.notification.NotificationService;

import java.util.ArrayList;
import java.util.List;

public class EquipmentService {

    private final List<EquipmentListener<?>> listeners = new ArrayList<>();

    public EquipmentService() {

    }

    public void registerListener(EquipmentListener<?> listener) {
        listeners.add(listener);
    }

    /**
     * Puts the equipment into its slot, replacing the one there, notifies the player, then every
     * listener that supports it.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void equip(BeeSwarmPlayer simulatorPlayer,
                      Equipment equipment,
                      boolean silent) {
        simulatorPlayer.setEquipment(equipment);

        if (!silent) {
            NotificationService.success(simulatorPlayer, "§aВы экипировали %s", equipment.getDisplayName());
        }

        for (EquipmentListener listener : listeners) {
            if (listener.supports(equipment)) {
                listener.onEquip(simulatorPlayer, equipment);
            }
        }
    }

    /**
     * Empties the slot of the equipment if it is the piece worn there, notifies the player, then
     * every listener that supports it.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void unequip(BeeSwarmPlayer simulatorPlayer, Equipment equipment) {
        EquipmentType type = equipment.getEquipmentType();
        if (simulatorPlayer.getEquipment(type).orElse(null) != equipment) return;

        simulatorPlayer.removeEquipment(type);
        NotificationService.success(simulatorPlayer, "§aВы сняли %s", equipment.getDisplayName());
        for (EquipmentListener listener : listeners) {
            if (listener.supports(equipment)) {
                listener.onUnequip(simulatorPlayer, equipment);
            }
        }
    }

}
