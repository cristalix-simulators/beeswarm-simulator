package dev.matswuuu.simulator.beeswarm.equipment.listener;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.GenericUtils;

public interface EquipmentListener<T extends Equipment> {

    default boolean supports(Equipment equipment) {
        return GenericUtils.matchByGenericInterface(getClass(), equipment);
    }

    void onEquip(BeeSwarmPlayer simulatorPlayer, T equipment);

    void onUnequip(BeeSwarmPlayer simulatorPlayer, T equipment);

}
