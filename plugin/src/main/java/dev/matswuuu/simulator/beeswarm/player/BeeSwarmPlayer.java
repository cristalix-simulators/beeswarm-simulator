package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.beeswarm.player.persistent.BeeSwarmPlayerDocument;
import dev.matswuuu.simulator.player.SimulatorPlayer;
import dev.matswuuu.simulator.player.SimulatorPlayerInventory;
import dev.matswuuu.simulator.player.SimulatorPlayerSettings;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayer extends SimulatorPlayer {

    private final Map<EquipmentType, Equipment> equipment = new EnumMap<>(EquipmentType.class);
    private final Map<Integer, HiveSlot> hiveSlots = new HashMap<>();

    public BeeSwarmPlayer(UUID id) {
        super(id);

        registerStatProvider(() ->
                equipment.values().stream()
                        .flatMap(item -> item.getStats().stream())
                        .toList()
        );
    }

    @SuppressWarnings("unchecked")
    public <T extends Equipment> Optional<T> getEquipment(EquipmentType type) {
        return Optional.ofNullable((T) equipment.get(type));
    }

    /**
     * Puts the equipment into its slot and marks it selected, unmarking the piece it replaces.
     */
    public void setEquipment(Equipment equipment) {
        Equipment previous = this.equipment.put(equipment.getEquipmentType(), equipment);
        if (previous != null && previous != equipment) {
            previous.setSelected(false);
        }
        equipment.setSelected(true);
        invalidateStatCache();
    }

    /**
     * Empties the slot and unmarks the piece that was in it.
     */
    public Optional<Equipment> removeEquipment(EquipmentType type) {
        Equipment removed = equipment.remove(type);
        if (removed != null) {
            removed.setSelected(false);
            invalidateStatCache();
        }
        return Optional.ofNullable(removed);
    }

    public Optional<HiveSlot> getHiveSlot(int slotId) {
        return Optional.ofNullable(hiveSlots.get(slotId));
    }

    @Override
    public SimulatorPlayerInventory createInventory() {
        return new BeeSwarmInventory();
    }

    @Override
    public SimulatorPlayerSettings createSettings() {
        return new BeeSwarmPlayerSettings();
    }

    @Override
    public SimulatorPlayerDocument<? extends SimulatorPlayer> toDocument() {
        BeeSwarmPlayerDocument document = new BeeSwarmPlayerDocument();
        document.write(this);
        return document;
    }

}
