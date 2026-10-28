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
    /**
     * Equipment names loaded from the document and not yet resolved into {@link Equipment}
     * by {@code BeeSwarmPlayerInitializer.initializeData}.
     */
    private final Map<EquipmentType, String> pendingEquipmentNames = new EnumMap<>(EquipmentType.class);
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
    public <T extends Equipment> T getEquipment(EquipmentType type) {
        return (T) equipment.get(type);
    }

    public void setEquipment(Equipment equipment) {
        this.equipment.put(equipment.getEquipmentType(), equipment);
        pendingEquipmentNames.remove(equipment.getEquipmentType());
        invalidateStatCache();
    }

    public Map<EquipmentType, String> getEquipmentNames() {
        Map<EquipmentType, String> names = new EnumMap<>(pendingEquipmentNames);
        equipment.forEach((type, item) -> names.put(type, item.getName()));
        return names;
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
