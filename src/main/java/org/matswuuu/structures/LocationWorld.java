package org.matswuuu.structures;

import com.google.gson.*;
import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.*;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.utils.GsonUtility;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class LocationWorld {

    String worldName;
    String localizedName;
    int beesRequired;
    Location spawn;
    World world;
    Map<UUID, Structure> structures;

    public LocationWorld(String worldName, String localizedName, int beesRequired, int[] s, Map<UUID, Structure> structures) {
        this.worldName = worldName;
        this.localizedName = localizedName;
        this.beesRequired = beesRequired;
        this.structures = structures;
        this.world = new WorldCreator(worldName).createWorld();
        this.spawn = new Location(world, s[0], s[1], s[2]);

        for (val e : world.getEntities())
            e.remove();
    }

    @GsonDeserializer(clazz = LocationWorld.class, files = {"worlds"})
    public static class Deserializer implements JsonDeserializer<LocationWorld> {

        @Override
        public LocationWorld deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val worldName = jsonObject.get("worldName").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val beesRequired = jsonObject.get("beesRequired").getAsInt();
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

            return new LocationWorld(worldName, localizedName, beesRequired, spawn, structures);
        }

    }

}
