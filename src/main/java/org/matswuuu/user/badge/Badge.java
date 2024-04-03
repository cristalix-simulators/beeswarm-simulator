package org.matswuuu.user.badge;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import org.matswuuu.bear.Quest;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public record Badge(String name,
                    String localizedName,
                    Map<BadgeType, BadgeLevel> levels) {

    @GsonDeserializer(clazz = Badge.class, files = {"badges"})
    public static class Deserializer implements JsonDeserializer<Badge> {
        @Override
        public Badge deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();

            val levels = new HashMap<BadgeType, BadgeLevel>();
            for (val j : jsonObject.get("levels").getAsJsonArray()) {
                val obj = j.getAsJsonObject();

                val badgeType = BadgeType.valueOf(
                        obj.get("type").getAsString());
                val itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
                val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

                val requirements = new EnumMap<Quest.Requirement, Map<String, Double>>(Quest.Requirement.class);
                for (val e : jsonObject.get("requirements").getAsJsonObject().entrySet()) {
                    val requirement = Quest.Requirement.valueOf(e.getKey());
                    Map<String, Double> map = GsonUtility.getGson(e.getValue(),
                            new TypeToken<Map<String, Double>>() {
                            }.getType());

                    requirements.put(requirement, map);
                }

                val level = new BadgeLevel(badgeType, itemReward, buffs, requirements, new HashMap<>());
                levels.put(badgeType, level);
            }

            return new Badge(name, localizedName, levels);
        }
    }
}
