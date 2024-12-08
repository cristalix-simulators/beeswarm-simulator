package dev.matswuuu.beeswarm.queue.service;

import dev.matswuuu.beeswarm.queue.TransferManager;
import dev.matswuuu.beeswarm.queue.util.Constants;
import dev.matswuuu.beeswarm.queue.util.GlobalUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ArmorStandService {

    Map<UUID, ArmorStand> armorStandMap = new HashMap<>();
    SchedulerService schedulerService;

    private ArmorStand createArmorStand() {
        var world = Bukkit.getWorld(Constants.DEFAULT_WORLD_NAME);
        var location = world.getSpawnLocation();
        var craftWorld = (CraftWorld) world;
        var nmsEntity = craftWorld.createEntity(location, EntityType.ARMOR_STAND.getEntityClass());

        return craftWorld.addEntity(nmsEntity, CreatureSpawnEvent.SpawnReason.CUSTOM, e -> {
            e.teleport(location);
            e.setInvulnerable(true);
            e.setGravity(false);
            e.setVisible(false);
        });
    }

    public void add(Player player) {
        var stand = createArmorStand();
        armorStandMap.put(player.getUniqueId(), stand);

        var armorStand = ((CraftArmorStand) stand).getHandle();
        schedulerService.runTaskLater(() ->
                GlobalUtil.activateBlockMove(player, armorStand), 5L);
    }

    public void remove(Player player) {
        var armorStand = armorStandMap.remove(player.getUniqueId());
        if (armorStand != null) armorStand.remove();
        player.resetTitle();
    }

}
