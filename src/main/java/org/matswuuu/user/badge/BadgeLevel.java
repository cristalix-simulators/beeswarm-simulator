package org.matswuuu.user.badge;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.bear.Quest;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BadgeLevel {
    Badge.BadgeType type;
    Map<String, Integer> itemReward;
    Map<Stats, Double> buffs;
    Map<Quest.Requirement, Map<String, Double>> requirements;
    Map<Quest.Requirement, Map<String, Double>> completed = new HashMap<>();

    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public void complete(Quest.Requirement requirement, Map<String, Double> map) {
        if (!completed.containsKey(requirement) || (state != Quest.State.IN_PROGRESS)) return;

        val completedMap = completed.get(requirement);
        for (val e : map.entrySet())
            completedMap.merge(e.getKey(), e.getValue(), Double::sum);

        state = checkCompletion();
    }

    private Quest.State checkCompletion() {
        for (val requirementEntry : requirements.entrySet()) {
            val requirementMap = requirementEntry.getValue();
            val completedMap = completed.get(requirementEntry.getKey());

            for (val e : requirementMap.entrySet()) {
                val key = e.getKey();
                if (!completedMap.containsKey(key) ||
                        (completedMap.get(key) < e.getValue())) return Quest.State.COMPLETED;
            }
        }

        return Quest.State.IN_PROGRESS;
    }

    @GsonDeserializer(clazz = Badge.class, files = {"badges"})
    public static class Deserializer implements JsonDeserializer<BadgeLevel> {
        @Override
        public BadgeLevel deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val badgeType = Badge.BadgeType.valueOf(
                    jsonObject.get("type").getAsString());
            val itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffsReward"));

            val requirements = new EnumMap<Quest.Requirement, Map<String, Double>>(Quest.Requirement.class);
            for (val e : jsonObject.get("requirements").getAsJsonObject().entrySet()) {
                val requirement = Quest.Requirement.valueOf(e.getKey());
                Map<String, Double> map = GsonUtility.getGson(e.getValue(),
                        new TypeToken<Map<String, Double>>() {}.getType());

                requirements.put(requirement, map);
            }

            return new BadgeLevel(badgeType, itemReward, buffs, requirements);
        }
    }
}
