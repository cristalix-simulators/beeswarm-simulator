package dev.matswuuu.simulator.beeswarm.player.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.persistent.EquipmentDocument;
import dev.matswuuu.simulator.beeswarm.hive.persistent.HiveSlotDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private Map<EquipmentType, EquipmentDocument<?>> equipment = new EnumMap<>(EquipmentType.class);
    private List<HiveSlotDocument> hiveSlots = new ArrayList<>();

    @Override
    protected BeeSwarmPlayer createPlayer(UUID playerId) {
        return new BeeSwarmPlayer(playerId);
    }

    @Override
    protected PlayerSettingsDocument<?> createSettings() {
        return new BeeSwarmPlayerSettingsDocument();
    }

    @Override
    public void write(BeeSwarmPlayer player) {
        super.write(player);
        Map<EquipmentType, EquipmentDocument<?>> equipmentDocuments = new EnumMap<>(EquipmentType.class);
        player.getEquipment().forEach((type, item) ->
                equipmentDocuments.put(type, GameObjectDocument.<Equipment, EquipmentDocument<Equipment>>from(item)));
        setEquipment(equipmentDocuments);
        setHiveSlots(player.getHiveSlots().entrySet().stream()
                .map(entry -> HiveSlotDocument.from(entry.getKey(), entry.getValue()))
                .toList());
    }

    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = super.read();
        if (equipment != null) {
            equipment.values().forEach(document ->
                    player.setEquipment(GameObjectDocument.to(document)));
        }
        if (hiveSlots != null) {
            hiveSlots.forEach(document ->
                    player.getHiveSlots().put(document.getSlotId(), HiveSlotDocument.to(document)));
        }
        return player;
    }

}
