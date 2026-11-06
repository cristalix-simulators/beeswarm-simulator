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
    public void equip(BeeSwarmPlayer simulatorPlayer, Equipment equipment) {
        simulatorPlayer.setEquipment(equipment);
        NotificationService.success(simulatorPlayer, "§aВы экипировали %s", equipment.getDisplayName());
        for (EquipmentListener listener : listeners) {
            if (listener.supports(equipment)) {
                listener.onEquip(simulatorPlayer, equipment);
            }
        }
    }

}
