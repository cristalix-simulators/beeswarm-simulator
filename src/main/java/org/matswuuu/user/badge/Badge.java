package org.matswuuu.user.badge;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

public record Badge(String name,
                    String localizedName,
                    List<JsonElement> levels) {

    @GsonDeserializer(clazz = Badge.class, files = {"badges"})
    public static class Deserializer implements JsonDeserializer<Badge> {

        @Override
        public Badge deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();

            val levels = new ArrayList<JsonElement>();
            for (val j : jsonObject.get("levels").getAsJsonArray())
                levels.add(j);

            return new Badge(name, localizedName, levels);
        }

    }

    public enum BadgeType {
        CADET,
        HOTSHOT,
        ACE,
        MASTER,
        GRANDMASTER
    }

}
