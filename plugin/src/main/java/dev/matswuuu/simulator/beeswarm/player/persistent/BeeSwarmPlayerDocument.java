package dev.matswuuu.simulator.beeswarm.player.persistent;

import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private Map<EquipmentType, String> equipment = new EnumMap<>(EquipmentType.class);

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
        setEquipment(player.getEquipmentNames());
    }

    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = super.read();
        if (equipment != null) {
            player.getPendingEquipmentNames().putAll(equipment);
        }
        return player;
    }

}
