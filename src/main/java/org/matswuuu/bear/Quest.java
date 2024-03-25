package org.matswuuu.bear;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class Quest {
    final String name;
    final String start;
    final String during;
    final String completion;
    final long honeyReward;
    final Map<String, Integer> itemReward;
    final Map<Requirement, Map<String, Double>> requirements;
    final Map<Requirement, Map<String, Double>> completed;

    @Setter
    State state = State.IN_PROGRESS;

    public void complete(Requirement requirement, Map<String, Double> map) {
        if (!completed.containsKey(requirement) || (state != State.IN_PROGRESS)) return;

        val completedMap = completed.get(requirement);
        for (val e : map.entrySet())
            completedMap.merge(e.getKey(), e.getValue(), Double::sum);

        state = checkCompletion();
    }

    private State checkCompletion() {
        for (val requirementEntry : requirements.entrySet()) {
            val requirementMap = requirementEntry.getValue();
            val completedMap = completed.get(requirementEntry.getKey());

            for (val e : requirementMap.entrySet()) {
                val key = e.getKey();
                if (!completedMap.containsKey(key) ||
                        (completedMap.get(key) < e.getValue())) return State.COMPLETED;
            }
        }

        return State.IN_PROGRESS;
    }

    public enum State {
        IN_PROGRESS,
        COMPLETED,
        FINISHED
    }

    public enum Requirement {
        COLLECT_ANY_POLLEN_FROM_FIELD, // field: amount
        COLLECT_COLOR_POLLEN_FROM_FIELD, // fieldCOLOR: amount
        COLLECT_GOO_FROM_FIELD, // field: amount
        COLLECT_ANY_POLLEN, // POLLEN: amount
        COLLECT_COLOR_POLLEN, // color: amount
        COLLECT_GOO, // GOO: amount

        KILL_MOB
    }

    @GsonDeserializer(clazz = Quest.class, files = {"quest"})
    public static class Deserializer implements JsonDeserializer<Quest> {
        @Override
        public Quest deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val start = jsonObject.get("start").getAsString();
            val during = jsonObject.get("during").getAsString();
            val completion = jsonObject.get("completion").getAsString();
            val honeyReward = jsonObject.get("honeyReward").getAsLong();
            val itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));

            val requirements = new EnumMap<Requirement, Map<String, Double>>(Requirement.class);
            for (val e : jsonObject.get("requirements").getAsJsonObject().entrySet()) {
                val requirement = Requirement.valueOf(e.getKey());
                Map<String, Double> map = GsonUtility.getGson(e.getValue(),
                        new TypeToken<Map<String, Double>>(){}.getType());

                requirements.put(requirement, map);
            }
            val completed = new EnumMap<Requirement, Map<String, Double>>(Requirement.class);
            for (val r : requirements.keySet())
                completed.put(r, new HashMap<>());

            return new Quest(name, start, during, completion, honeyReward, itemReward, requirements, completed);
        }
    }
}
