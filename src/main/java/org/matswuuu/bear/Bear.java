package org.matswuuu.bear;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Bear {
    String name;
    Location loc;
    Map<String, JsonElement> quests;

    @GsonDeserializer(clazz = Bear.class, files = {"black"})
    public static class Deserializer implements JsonDeserializer<Bear> {
        @Override
        public Bear deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val world = Bukkit.getWorld(
                    jsonObject.get("world").getAsString());
            val pos = GsonUtility.getGson(jsonObject.get("pos"), int[].class);
            val loc = new Location(world, pos[0], pos[1], pos[2]).add(0.5, 0, 0.5);

            Map<String, JsonElement> quests = new LinkedHashMap<>();
            for (val q : jsonObject.get("quests").getAsJsonArray())
                quests.put(q.getAsJsonObject().get("name").getAsString(), q);

            return new Bear(name, loc, quests);
        }
    }
}
