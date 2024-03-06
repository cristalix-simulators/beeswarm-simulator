package org.matswuuu.structures;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.EventListener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.field.Field;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@EventListener
@Singleton
public final class WorldsManager implements Listener {
    private final GsonManager gsonManager;
    private final UserManager userManager;
    private final Map<String, LocationWorld> worlds = new HashMap<>();

    @Inject
    public WorldsManager(GsonManager gsonManager, UserManager userManager) {
        this.gsonManager = gsonManager;
        this.userManager = userManager;

        try (val is = new FileInputStream(new File(CONFIG_PATH,"worlds.json"))) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val gson = new GsonBuilder()
                    .registerTypeAdapter(LocationWorld.class, new LocationWorld.Deserializer())
                    .create();
            val array = (JsonArray) gson.fromJson(json, JsonArray.class);

            for (val l : array) {
                val locationWorld = gson.fromJson(l, LocationWorld.class);
                worlds.put(locationWorld.getWorldName(), locationWorld);
            }
        } catch (IOException ignore) {}
    }

    private void loadStructures(Player player) {
        val worldName = player.getWorld().getName();
        val world = getLocationWorld(worldName);

        val outData = new ModTransfer().writeString(worldName);
        world.getStructures().values() .forEach(structure ->
                outData.writeDouble(structure.getX1())
                        .writeDouble(structure.getY1())
                        .writeDouble(structure.getZ1())
                        .writeDouble(structure.getX2())
                        .writeDouble(structure.getY2())
                        .writeDouble(structure.getZ2()));

        outData.send("bss:load_structures", player);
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

        throw new RuntimeException("no structure found");
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val user = userManager.getUser(player);
        val playerWorld = player.getWorld();

        val startWorld = worlds.get("start").getWorld();
        new ModTransfer()
            .writeBoolean(playerWorld.equals(startWorld))
            .send("bss:slot_control");

//        val effect = (FieldEffect) user.getEffects().get(EFFECT_NAME);
//        if (effect != null) effect.controlParticles(player);

        loadStructures(player);
        teleportToSpawn(player, playerWorld);
    }

    @EventHandler
    public void onBeeSwarmLoaded(PlayerBeeSwarmLoaded event) {
        val player = event.getPlayer();
        loadStructures(player);
    }
}
