package org.matswuuu.structures;

import com.google.gson.*;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;

import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

@Getter
public class LocationWorld {
    private final String worldName;
    private final String localizedName;
    private final Location spawn;
    private final World world;
    private final Set<Structure> structures;

    public LocationWorld(String worldName, String localizedName, int x, int y,
                         int z, Set<Structure> structures) {
        this.worldName = worldName;
        this.localizedName = localizedName;
        this.structures = structures;

        world = Bukkit.getServer().createWorld(new WorldCreator(worldName));
        this.spawn = new Location(world, x, y, z);
    }

    @ConfigDeserializer
    public static class Deserializer implements JsonDeserializer<LocationWorld> {
        @Override
        public LocationWorld deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val worldName = jsonObject.get("worldName").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val spawn = jsonObject.get("spawn").getAsJsonArray();
            System.out.println(spawn);
            val structures = new HashSet<Structure>();
            if (jsonObject.has("structures")) {
                for (val list : jsonObject.get("structures").getAsJsonArray()) {
                    for (val s : list.getAsJsonArray()) {
//                        val structure = (Structure) switch (list.getAsString()) {
//                            case "boosters" -> context.deserialize(s, Booster.class);
//                            case "instant_converters" -> context.deserialize(s, InstantConverter.class);
//                            default -> throw new IllegalStateException("Unexpected value: " + list.getAsString());
//                        };

                      //  structures.add(structure);
                    }
                }
            }

            return new LocationWorld(worldName, localizedName, spawn.get(0).getAsInt(),
                    spawn.get(1).getAsInt(), spawn.get(2).getAsInt(), structures);
        }
    }
}
