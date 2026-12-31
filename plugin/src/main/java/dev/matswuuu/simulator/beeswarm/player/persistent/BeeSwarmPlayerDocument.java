package dev.matswuuu.simulator.beeswarm.player.persistent;

import dev.matswuuu.simulator.beeswarm.blender.persistent.BlenderCraftDocument;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.persistent.EquipmentDocument;
import dev.matswuuu.simulator.beeswarm.hive.persistent.HiveSlotDocument;
import dev.matswuuu.simulator.beeswarm.mob.Mob;
import dev.matswuuu.simulator.beeswarm.mob.persistent.MobDocument;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import dev.matswuuu.simulator.player.persistence.SimulatorPlayerDocument;
import dev.matswuuu.simulator.settings.persistence.PlayerSettingsDocument;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@Data
public class BeeSwarmPlayerDocument extends SimulatorPlayerDocument<BeeSwarmPlayer> {

    private List<HiveSlotDocument> hiveSlots = new ArrayList<>();
    private List<MobDocument> mobs = new ArrayList<>();
    private Map<String, Long> instantConverterCooldownEnds = new HashMap<>();
    private BlenderCraftDocument blenderCraft;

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
        setHiveSlots(player.getHiveSlots().entrySet().stream()
                .map(entry -> HiveSlotDocument.from(entry.getKey(), entry.getValue()))
                .toList());
        setMobs(player.getMobs().values().stream()
                .filter(Mob::isSaveHealth)
                .map(MobDocument::from)
                .toList());
        long now = System.currentTimeMillis();
        // Expired cooldowns are dropped instead of being saved forever
        setInstantConverterCooldownEnds(player.getInstantConverterCooldownEnds().entrySet().stream()
                .filter(entry -> entry.getValue() > now)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
        setBlenderCraft(player.getBlenderCraft() == null ? null : BlenderCraftDocument.from(player.getBlenderCraft()));
    }

    @Override
    public BeeSwarmPlayer read() {
        BeeSwarmPlayer player = super.read();
        if (hiveSlots != null) {
            hiveSlots.forEach(document ->
                    player.getHiveSlots().put(document.getSlotId(), HiveSlotDocument.to(document)));
        }
        if (mobs != null) {
            mobs.forEach(document -> player.getMobs().put(document.getId(), MobDocument.to(document)));
        }
        if (instantConverterCooldownEnds != null) {
            player.getInstantConverterCooldownEnds().putAll(instantConverterCooldownEnds);
        }
        if (blenderCraft != null) {
            player.setBlenderCraft(BlenderCraftDocument.to(blenderCraft));
        }
        return player;
    }

}
