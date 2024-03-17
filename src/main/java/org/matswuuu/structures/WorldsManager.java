package org.matswuuu.structures;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.annotations.EventListener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoadedEvent;
import org.matswuuu.events.structure.PlayerPressStructureEvent;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.util.*;

@Manager
@EventListener
@Singleton
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldsManager implements Listener {
    Map<String, LocationWorld> worlds = new LinkedHashMap<>();

    @Inject
    public WorldsManager() {
        List<LocationWorld> gsonList = GsonUtility.getGsonList("worlds.json");
        for (val g : gsonList)
            worlds.put(g.getWorldName(), g);

        ModTransfer.registerChannel("bss:tp_world", (p, data) -> {
            val w = worlds.get(data.readString());
            p.teleport(w.getSpawn());
        });

        ModTransfer.registerChannel("bss:structure_press", (p, data) -> {
            val uuid = data.readUUID();
            val structure = getStructure(uuid);

            User user = p.getBungeePlayer();
            val time = user.getCooldowns().get(structure.getKey());

            if (time != null) {
                if (time > System.currentTimeMillis() - structure.getCooldown() * 1_000) {
                    Anime.killboardMessage(p, "§cПерезарядка...");
                    return;
                }
            }

            new PlayerPressStructureEvent(p, structure).callEvent();
        });
    }

    private void teleportToSpawn(Player player, World world) {
        val worldLocation = getLocationWorld(world);
        player.teleport(worldLocation.getSpawn().toCenterLocation());
    }

    public LocationWorld getLocationWorld(World world) {
        return worlds.get(world.getName());
    }

    public LocationWorld getLocationWorld(String worldName) {
        return worlds.get(worldName);
    }

    public Structure getStructure(UUID uuid) {
        for (val w : worlds.values()) {
            val structures = w.getStructures();
            if (structures.containsKey(uuid)) return structures.get(uuid);
        }

        throw new RuntimeException("should not get here");
    }

    private void loadStructures(Player player) {
        val entries = worlds.entrySet();
        for (val e : entries) {
            val outData = new ModTransfer();

            outData.writeString(e.getKey());

            val structuresEntries = e.getValue().getStructures().entrySet();
            for (val e2 : structuresEntries) {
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

            outData.send("bss:load_structures", player);
        }
    }

    private void loadWorldsGui() {
        val outData = new ModTransfer();
        val values = worlds.values();

        for (val w : values) {
            outData.writeString(w.getWorldName());
            outData.writeString(w.getWorldName());
            outData.writeString(w.getLocalizedName());
        }

        outData.send("bss:load_worlds_gui");
    }


    @EventHandler
    public void onBeeSwarmLoaded(PlayerBeeSwarmLoadedEvent event) {
        val player = event.getPlayer();

        new ModTransfer()
                .writeString(player.getWorld().getName())
                .send("bss:world_changed", player);

        loadStructures(player);
        loadWorldsGui();
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        new ModTransfer()
                .writeString(playerWorld.getName())
                .send("bss:world_changed", player);

        val startWorld = worlds.get("start").getWorld();
        new ModTransfer()
            .writeBoolean(playerWorld.equals(startWorld))
            .send("bss:slot_control", player);

        teleportToSpawn(player, playerWorld);
    }
}
