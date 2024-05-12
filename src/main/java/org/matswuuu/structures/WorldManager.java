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
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class WorldManager implements Manager {

    String type = "beeswarm";
    Map<String, WorldData> worlds = new LinkedHashMap<>();
    Map<String, LoadedMap<World>> maps = new HashMap<>();
    GsonManager gsonManager;
    StructureManager structureManager;

    @Inject
    public WorldManager(GsonManager gsonManager, StructureManager structureManager) {
        this.gsonManager = gsonManager;
        this.structureManager = structureManager;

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

        AdvancedModTransfer.registerUserChannel("bss:structure_press", this::structurePress);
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
        val points = map.getBuildWorldState().getPoints().get("spawn");
        if (points != null) {
            val point = points.getFirst();
            val v3 = point.getV3();

            player.teleport(new Location(world, v3.getX() + 0.5, v3.getY(), v3.getZ() + 0.5,
                    0, Float.parseFloat(point.getTag())));
        }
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

    public Structure getStructure(UUID uuid) {
        for (val w : worlds.values()) {
            val structures = w.structures();
            if (structures.containsKey(uuid)) return structures.get(uuid);
        }

        return null;
    }

    private void loadStructures(User user) {
        for (val e : worlds.entrySet()) {
            val outData = new AdvancedModTransfer().writeString(e.getKey());

            for (val e2 : e.getValue().structures().entrySet()) {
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
        val outData = new AdvancedModTransfer();
        val values = worlds.values();

        for (val w : values)
            outData.writeString(w.worldName())
                    .writeString(w.worldName())
                    .writeString(w.localizedName());

        outData.send("bss:load_worlds_gui", user);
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

    private void structurePress(User user, AdvancedModTransfer data) {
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

        new AdvancedModTransfer()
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

        val structures = new HashMap<UUID, Structure>();
        for (val e : map.getBuildWorldState().getPoints().entrySet())
            structures.putAll(structureManager.createStructure(e));

        return new WorldData(worldName, localizedName, beesRequired, structures, map);
    }

}
