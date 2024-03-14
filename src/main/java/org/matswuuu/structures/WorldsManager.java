package org.matswuuu.structures;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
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
import org.matswuuu.annotations.EventListener;
import org.matswuuu.annotations.Manager;
import org.matswuuu.events.PlayerBeeSwarmLoaded;
import org.matswuuu.shop.Shop;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.UserManager;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.wada.util.ModTransfer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Getter
@Manager
@EventListener
@Singleton
public final class WorldsManager implements Listener {
    private final UserManager userManager;
    private final Map<String, LocationWorld> worlds = new LinkedHashMap<>();

    @Inject
    public WorldsManager(UserManager userManager) {
        this.userManager = userManager;

        List<LocationWorld> gsonList = GsonUtility.getGsonList("worlds.json");
        for (val g : gsonList)
            worlds.put(g.getWorldName(), g);

        ModTransfer.registerChannel("bss:tp_world", (p, data) -> {
            val w = worlds.get(data.readString());
            p.teleport(w.getSpawn());
        });
    }

    private void loadStructures(Player player) {
        val worldName = player.getWorld().getName();
        val world = getLocationWorld(worldName);

        val outData = new ModTransfer();
        val structuresEntries = world.getStructures().entrySet();
        for (val e : structuresEntries) {
            val k = e.getKey();
            val v = e.getValue();
            outData.writeUUID(k)
                    .writeString(v.getChannel())
                    .writeDouble(v.getX1())
                    .writeDouble(v.getY1())
                    .writeDouble(v.getZ1())
                    .writeDouble(v.getX2())
                    .writeDouble(v.getY2())
                    .writeDouble(v.getZ2());
        }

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

        throw new RuntimeException("should not get here");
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

        val outData = new ModTransfer();
        val values = worlds.values();

        for (val w : values) {
            outData.writeString(w.getWorldName());
            outData.writeString(w.getWorldName());
            outData.writeString(w.getLocalizedName());
        }

        outData.send("bss:load_worlds_gui");
    }
}
