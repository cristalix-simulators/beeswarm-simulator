package org.matswuuu.world;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.matswuuu.event.user.UserJoinEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.Utils;
import org.matswuuu.user.User;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.build.models.Box;
import ru.cristalix.core.build.models.IZone;
import ru.cristalix.core.build.models.Point;
import ru.cristalix.core.build.models.Schematic;
import ru.cristalix.core.map.*;

import java.util.*;
import java.util.stream.Collectors;

@Service
@ConfigurationProperties("world")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldService implements Listener {

    String type = "beeswarm";

    @Setter
    @Getter
    @NonFinal
    List<WorldData> worlds;

    @PostConstruct
    public void init() {
        val api = CoreApi.get();
        api.registerService(IMapService.class, new MapService());
        val mapService = IMapService.get();
        var bukkitWorldLoader = BukkitWorldLoader.INSTANCE;

        var maps = mapService.getAllMapsByType(type).stream()
                .collect(Collectors.toMap(MapListDataItem::get_id, MapListDataItem::getLatest));
        for (var e : maps.entrySet())
            worlds.stream()
                    .filter(w -> w.getWorldName().equals(e.getKey()))
                    .findFirst()
                    .ifPresent(worldData -> mapService.loadMap(e.getValue(), bukkitWorldLoader)
                            .thenAccept(worldData::setMap));

        AdvancedModTransfer.registerUserChannel("bss:update_worlds", this::update);
    }

    public WorldData getWorldData(String worldName) {
        return worlds.stream()
                .filter(w -> w.getWorldName().equals(worldName))
                .findFirst()
                .orElseThrow();
    }

    public WorldData getWorldData(World world) {
        return worlds.stream()
                .filter(worldData -> worldData.getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public WorldData getWorld(String zoneName) {
        for (val world : worlds) {
            val points = world.getMap().getBuildWorldState().getZones().get(zoneName);
            if (points != null) return world;
        }

        throw new RuntimeException(STR."No world was found for \{zoneName}");
    }

    public Pair<WorldData, Point> getPointAndWorld(String pointName) {
        for (val world : worlds) {
            val points = world.getMap().getBuildWorldState().getPoints().get(pointName);
            if (points != null) return new Pair<>(world, points.getFirst());
        }

        throw new RuntimeException(STR."No point was found for \{pointName}");
    }

    public Location getLocation(World world, Point point) {
        val v3 = point.getV3();

        return new Location(world, v3.getX(), v3.getY(), v3.getZ()).add(0.5, 0, 0.5);
    }

    public Location getLocation(String pointName) {
        val pair = getPointAndWorld(pointName);
        val world = pair.getFirst().getWorld();
        val v3 = pair.getSecond().getV3();

        return new Location(world, v3.getX(), v3.getY(), v3.getZ()).add(0.5, 0, 0.5);
    }

    @SuppressWarnings("unchecked")
    public <T extends IZone> Pair<WorldData, T> getZoneAndWorld(String name) {
        for (val world : worlds) {
            val zone = world.getMap().getBuildWorldState().getZones().get(name);
            if (zone != null) return new Pair<>(world, (T) zone);
        }

        throw new RuntimeException(STR."No zone was found for \{name}");
    }

    public Pair<WorldData, Schematic> getSchematicAndWorld(String name) {
        for (val world : worlds) {
            val schematic = world.getMap().getBuildWorldState().getSchematics().get(name);
            if (schematic != null) return new Pair<>(world, schematic);
        }

        throw new RuntimeException(STR."No zone was found for \{name}");
    }

    public List<Location> getVolume(World world, Box box) {
        val pos1 = box.getA();
        val pos2 = box.getB();

        val loc1 = new Location(world, pos1.getX(), pos1.getY(), pos1.getZ());
        val loc2 = new Location(world, pos2.getX(), pos2.getY(), pos2.getZ());

        return Utils.getVolume(loc1, loc2);
    }

    public void teleportToSpawn(Player player, World world) {
        val point = getPointAndWorld("spawn").getSecond();
        val v3 = point.getV3();
        val args = point.getTag().split("\\s+");
        val yaw = args.length >= 1 ? Float.parseFloat(args[0]) : 0;
        val pitch = args.length >= 2 ? Float.parseFloat(args[1]) : 0;

        player.teleport(new Location(
                world, v3.getX() + 0.5, v3.getY(), v3.getZ() + 0.5, yaw, pitch));
    }

    public void teleportToSpawn(Player player, String worldName) {
        teleportToSpawn(player, getWorldData(worldName).getWorld());
    }

    public void teleportToSpawn(User user, World world) {
        val player = user.getPlayer();
        teleportToSpawn(player, world);
    }

    public void teleportToSpawn(User user, String worldName) {
        teleportToSpawn(user, getWorldData(worldName).getWorld());
    }

    private void loadWorldsGui(User user) {
        val outData = new AdvancedModTransfer();

        for (val w : worlds)
            outData.writeString(w.getWorldName())
                    .writeString(w.getLocalizedName());

        outData.send("bss:load_worlds_gui", user);
    }

    public void update(User user, AdvancedModTransfer data) {
        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        val outData = new AdvancedModTransfer();

        for (val w : worlds)
            outData.writeString(w.getWorldName())
                    .writeBoolean(amount >= w.getBeesRequired());

        outData.send("bss:unlock_worlds", user);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onUserJoin(UserJoinEvent event) {
        val user = event.getUser();

        new AdvancedModTransfer()
                .writeString("start")
                .send("bss:change_world", user);

        loadWorldsGui(user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        new AdvancedModTransfer()
                .writeString(getWorldData(playerWorld).getWorldName())
                .send("bss:change_world", player);

        teleportToSpawn(player, playerWorld);
    }

}
