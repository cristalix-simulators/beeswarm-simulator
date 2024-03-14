package org.matswuuu.structures;

import com.google.gson.*;
import lombok.Getter;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Getter
public class LocationWorld {
    private final String worldName;
    private final String localizedName;
    private final Location spawn;
    private final World world;
    private final Map<UUID, Structure> structures;

    public LocationWorld(String worldName, String localizedName, int x, int y,
                         int z, Map<UUID, Structure> structures) {
        this.worldName = worldName;
        this.localizedName = localizedName;
        this.structures = structures;

        this.world = Bukkit.getServer().createWorld(new WorldCreator(worldName));
        this.spawn = new Location(world, x, y, z);
    }

    @GsonDeserializer(clazz = LocationWorld.class, files = {"worlds"})
    public static class Deserializer implements JsonDeserializer<LocationWorld> {
        @Override
        public LocationWorld deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val worldName = jsonObject.get("worldName").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            int[] spawn = context.deserialize(
                    jsonObject.get("spawn").getAsJsonArray(), int[].class);

            val structures = new HashMap<UUID, Structure>();
            if (jsonObject.has("structures")) {
                val structuresJson = jsonObject.get("structures").getAsJsonObject();
                val entries = structuresJson.entrySet();

                for (val e : entries) {
                    for (val v : e.getValue().getAsJsonArray())
                        structures.put(UUID.randomUUID(), GsonUtility.getGson(v, e.getKey()));
                }
            }

            return new LocationWorld(worldName, localizedName, spawn[0], spawn[1], spawn[2], structures);
        }
    }
}
