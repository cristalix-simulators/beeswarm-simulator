package org.matswuuu.structures;

import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.Utils;
import org.matswuuu.event.structure.UserPressStructureEvent;
import org.matswuuu.user.User;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.build.models.Box;
import ru.cristalix.core.build.models.IZone;
import ru.cristalix.core.build.models.Point;
import ru.cristalix.core.build.models.Schematic;
import ru.cristalix.core.map.BukkitWorldLoader;
import ru.cristalix.core.map.IMapService;
import ru.cristalix.core.map.LoadedMap;
import ru.cristalix.core.map.MapService;

import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldManager implements Manager {

    String type = "beeswarm";
    @Getter
    Map<String, WorldData> worlds = new LinkedHashMap<>();
    Map<String, LoadedMap<World>> maps = new HashMap<>();
    GsonManager gsonManager;

    @Inject
    public WorldManager(GsonManager gsonManager) {
        this.gsonManager = gsonManager;

        val api = CoreApi.get();
        api.registerService(IMapService.class, new MapService());
        val mapService = IMapService.get();

        for (val map : mapService.getAllMapsByType(type)) {
            val id = map.get_id();
            val loadedMap = mapService.loadMap(map.getLatest(), BukkitWorldLoader.INSTANCE).join();

            maps.put(id, loadedMap);
        }

        for (val j : GsonUtility.readJsonArray("structures/worlds.json")) {
            val world = deserialize(j);
            worlds.put(world.worldName(), world);
        }
    }

    public WorldData getWorldData(String name) {
        return worlds.get(name);
    }

    public WorldData getWorld(String zoneName) {
        for (val world : worlds.values()) {
            val points = world.map().getBuildWorldState().getZones().get(zoneName);
            if (points != null) return world;
        }

        throw new RuntimeException(STR."No world was found for \{zoneName}");
    }

    public Pair<WorldData, Point> getPointAndWorld(String pointName) {
        for (val world : worlds.values()) {
            val points = world.map().getBuildWorldState().getPoints().get(pointName);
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
        for (val world : worlds.values()) {
            val zone = world.map().getBuildWorldState().getZones().get(name);
            if (zone != null) return new Pair<>(world, (T) zone);
        }

        throw new RuntimeException(STR."No zone was found for \{name}");
    }

    public Pair<WorldData, Schematic> getSchematicAndWorld(String name) {
        for (val world : worlds.values()) {
            val schematic = world.map().getBuildWorldState().getSchematics().get(name);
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

    public Location getLocation(JsonElement json) {
        val jsonObject = json.getAsJsonObject();
        val world = getWorldData(jsonObject.get("world").getAsString()).getWorld();
        val coordinates = gsonManager.getGson(jsonObject.get("coordinates"), double[].class);

        return new Location(world, coordinates[0], coordinates[1], coordinates[2]);
    }

    public void teleportToSpawn(Player player, World world) {
        val map = getWorldData(world).map();
        val point = map.getBuildWorldState().getPoints().get("spawn").getFirst();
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

    public WorldData getWorldData(World world) {
        return worlds.values().stream()
                .filter(w -> w.getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    private void loadWorldsGui(Player player) {
        val outData = new AdvancedModTransfer();

        for (val w : worlds.values())
            outData.writeString(w.worldName())
                    .writeString(w.worldName())
                    .writeString(w.localizedName());

        outData.send("bss:load_worlds_gui", player);
    }

    public void unlockWorldsGui(User user) {
        val outData = new AdvancedModTransfer();
        val values = worlds.values();

        val amount = user.getBees().values().stream()
                .filter(Objects::nonNull)
                .count();

        for (val w : values)
            outData.writeString(w.worldName())
                    .writeBoolean(amount >= w.beesRequired());

        outData.send("bss:unlock_worlds", user);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        val player = event.getPlayer();
        User user = player.getBungeePlayer();

        new AdvancedModTransfer()
                .writeString("start")
                .send("bss:change_world", user);

        loadWorldsGui(player);
        unlockWorldsGui(user);
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        val player = event.getPlayer();
        val playerWorld = player.getWorld();

        new AdvancedModTransfer()
                .writeString(getWorldData(playerWorld).worldName())
                .send("bss:change_world", player);

        teleportToSpawn(player, playerWorld);
    }

    public WorldData deserialize(JsonElement json) {
        val jsonObject = json.getAsJsonObject();

        val worldName = jsonObject.get("worldName").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val beesRequired = jsonObject.get("beesRequired").getAsInt();
        val map = maps.get(STR."\{type}_\{worldName}");

        return new WorldData(worldName, localizedName, beesRequired, map);
    }

}
