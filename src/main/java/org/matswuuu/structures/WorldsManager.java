package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.utils.UserModTransfer;
import org.matswuuu.utils.Utils;
import org.matswuuu.utils.annotations.Manager;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldsManager implements Listener {

    Map<String, LocationWorld> worlds = new LinkedHashMap<>();

    @Inject
    public WorldsManager() {
        List<LocationWorld> gsonList = GsonUtility.getGsonList("structures/worlds.json");
        for (val g : gsonList)
            worlds.put(g.getWorldName(), g);

        ModTransfer.registerChannel("bss:tp_world", (p, data) -> {
            val w = worlds.get(data.readString());
            p.teleport(w.getSpawn());
        });
        UserModTransfer.registerUserChannel("bss:structure_press", this::structurePress);
    }

    public void teleportToSpawn(Player player, World world) {
        val worldLocation = getWorld(world);
        player.teleport(worldLocation.getSpawn().toCenterLocation());
    }

    public void teleportToSpawn(Player player, String worldName) {
        teleportToSpawn(player, Bukkit.getWorld(worldName));
    }

    public void teleportToSpawn(User user, World world) {
        val player = user.getPlayer();
        teleportToSpawn(player, world);
    }

    public void teleportToSpawn(User user, String worldName) {
        teleportToSpawn(user, Bukkit.getWorld(worldName));
    }

    public LocationWorld getWorld(World world) {
        return worlds.get(world.getName());
    }

    public LocationWorld getWorld(String worldName) {
        return worlds.get(worldName);
    }

    public Structure getStructure(UUID uuid) {
        for (val w : worlds.values()) {
            val structures = w.getStructures();
            if (structures.containsKey(uuid)) return structures.get(uuid);
        }

        throw new RuntimeException("should not get here");
    }

    private void loadStructures(User user) {
        for (val e : worlds.entrySet()) {
            val outData = new UserModTransfer().writeString(e.getKey());

            for (val e2 : e.getValue().getStructures().entrySet()) {
                val k = e2.getKey();
                val v = e2.getValue();

                outData.writeUUID(k)
                        .writeDouble(v.getX1())
                        .writeDouble(v.getY1())
                        .writeDouble(v.getZ1())
                        .writeDouble(v.getX2())
                        .writeDouble(v.getY2())
                        .writeDouble(v.getZ2());
            }

            outData.send("bss:load_structures", user);
        }
    }

    private void loadWorldsGui(User user) {
        val outData = new UserModTransfer();
        val values = worlds.values();

        for (val w : values)
            outData.writeString(w.getWorldName())
                    .writeString(w.getWorldName())
                    .writeString(w.getLocalizedName());

        outData.send("bss:load_worlds_gui", user);
    }

    public void unlockWorldsGui(User user) {
        val outData = new UserModTransfer();
        val values = worlds.values();

        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        for (val w : values)
            outData.writeString(w.getWorldName())
                    .writeBoolean(amount >= w.getBeesRequired());

        outData.send("bss:unlock_worlds", user);
    }

    private void structurePress(User user, UserModTransfer data) {
        val uuid = data.readUUID();
        val structure = getStructure(uuid);

        val time = user.getCooldowns().get(structure.getKey());
        if (time != null) {
            if (time > System.currentTimeMillis() - structure.getCooldown()) {
                Utils.sendMessage(user, "beeswarm.command.cooldown");
                return;
            }
        }

        new UserPressStructureEvent(user, structure).callEvent();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        new UserModTransfer()
                .writeString("start")
                .send("bss:change_world", user);

        loadStructures(user);
        loadWorldsGui(user);
        unlockWorldsGui(user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        new UserModTransfer()
                .writeString(playerWorld.getName())
                .send("bss:change_world", player);

        teleportToSpawn(player, playerWorld);
    }

}
