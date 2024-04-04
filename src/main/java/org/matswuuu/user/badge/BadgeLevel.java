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
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeLevel {
    Badge.BadgeType type;
    int tickets;
    Map<Stats, Double> buff;
    Pair<Quest.Requirement, Map<String, Double>> requirement;
    Pair<Quest.Requirement, Map<String, Double>> completed;

    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public BadgeLevel(Badge.BadgeType type, int tickets, Map<Stats, Double> buff, Pair<Quest.Requirement, Map<String, Double>> requirement) {
        this.type = type;
        this.tickets = tickets;
        this.buff = buff;
        this.requirement = requirement;

        completed = new Pair<>(requirement.first(), new HashMap<>());
    }

    public void complete(Quest.Requirement requirement, Map<String, Double> map) {
        if ((completed.first() != requirement) || (state != Quest.State.IN_PROGRESS)) return;

        val completedMap = completed.second();
        for (val e : map.entrySet())
            completedMap.merge(e.getKey(), e.getValue(), Double::sum);

        state = checkCompletion();
    }

    private Quest.State checkCompletion() {
        val requirementMap = requirement.second();
        val completedMap = completed.second();

        for (val e : requirementMap.entrySet()) {
            val key = e.getKey();
            if (!completedMap.containsKey(key) ||
                    (completedMap.get(key) < e.getValue())) return Quest.State.COMPLETED;
        }

        return Quest.State.IN_PROGRESS;
    }

    @GsonDeserializer(clazz = BadgeLevel.class, files = {"badges"})
    public static class Deserializer implements JsonDeserializer<BadgeLevel> {
        @Override
        public BadgeLevel deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val badgeType = Badge.BadgeType.valueOf(
                    jsonObject.get("type").getAsString());
            val tickets = jsonObject.get("tickets").getAsInt();
            val buff = GsonUtility.getBuffsMap(jsonObject.get("buff"));

            val requirementEntry = jsonObject.get("requirement").getAsJsonObject()
                    .entrySet().stream().toList().getFirst();

            val r = Quest.Requirement.valueOf(requirementEntry.getKey());
            Map<String, Double> map = GsonUtility.getGsonMap(requirementEntry.getValue(),
                        new TypeToken<Map<String, Double>>() {}.getType());

            val requirement = new Pair<>(r, map);

            return new BadgeLevel(badgeType, tickets, buff, requirement);
        }
    }
}
