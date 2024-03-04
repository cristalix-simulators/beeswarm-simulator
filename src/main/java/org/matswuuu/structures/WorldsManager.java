package org.matswuuu.structures;

import com.google.gson.JsonParser;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.val;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.GsonManager;
import org.matswuuu.annotations.EventListener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.user.UserManager;
import ru.cristalix.wada.util.ModTransfer;

import java.io.IOException;
import java.lang.management.GarbageCollectorMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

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

        try (val reader = Files.newBufferedReader(Paths.get("worlds.json"),
                StandardCharsets.UTF_8)) {

            val parser = new JsonParser();
            val array = parser.parse(reader).getAsJsonArray();

            for (val l : array) {
                val locationWorld = gsonManager.fromJson(l.getAsJsonObject(), LocationWorld.class);
                worlds.put(locationWorld.getWorldName(), locationWorld);
            }
        } catch (IOException ignore) {}
    }

    private void loadStructures(Player player) {
        val worldName = player.getWorld().getName();
        val world = worlds.get(worldName);

        val outData = new ModTransfer().writeString(worldName);
        world.getStructures().forEach(structure ->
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
