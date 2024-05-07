package org.matswuuu.bear;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Quest {

    String name;
    String localizedName;
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Integer> itemReward;
    Map<Requirement, Map<String, Double>> requirements;
    Map<Requirement, Map<String, Double>> completed;

    @Setter
    @NonFinal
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
                        (completedMap.get(key) < e.getValue())) return State.IN_PROGRESS;
            }
        }

        return State.COMPLETED;
    }

    public enum State {
        IN_PROGRESS,
        COMPLETED,
        FINISHED
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @AllArgsConstructor
    public enum Requirement {
        COLLECT_ANY_POLLEN_FROM_FIELD("beeswarm.quest.collectanypollenfromfield.template"),
        COLLECT_RED_POLLEN_FROM_FIELD("beeswarm.quest.collectredpollenfromfield.template"),
        COLLECT_BLUE_POLLEN_FROM_FIELD("beeswarm.quest.collectbluepollenfromfield.template"),
        COLLECT_WHITE_POLLEN_FROM_FIELD("beeswarm.quest.collectwhitepollenfromfield.template"),
        COLLECT_GOO_FROM_FIELD("beeswarm.quest.collectgoofromfield.template"),
        COLLECT_ANY_POLLEN("beeswarm.quest.collectanypollen.template"),
        COLLECT_RED_POLLEN("beeswarm.quest.collectredpollen.template"),
        COLLECT_BLUE_POLLEN("beeswarm.quest.collectbluepollen.template"),
        COLLECT_WHITE_POLLEN("beeswarm.quest.collectwhitepollen.template"),
        COLLECT_GOO("beeswarm.quest.collectgoo.template"),

        MAKE_HONEY("beeswarm.quest.makehoney.template"),
        ADD_BATTLEPOINT("beeswarm.quest.addbattlepoint.template"),

        COMPLETE_QUEST("beeswarm.quest.completequest.template"),

        KILL_MOB("beeswarm.quest.killmob.template");

        String template;
    }

    @GsonDeserializer(clazz = Quest.class, files = {"quest"})
    public static class Deserializer implements JsonDeserializer<Quest> {

        @Override
        public Quest deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val start = jsonObject.get("start").getAsString();
            val during = jsonObject.get("during").getAsString();
            val completion = jsonObject.get("completion").getAsString();
            val honeyReward = jsonObject.get("honeyReward").getAsLong();
            val itemReward = GsonUtility.getItemMap(jsonObject.get("itemReward"));

            val requirements = new EnumMap<Requirement, Map<String, Double>>(Requirement.class);
            for (val e : jsonObject.get("requirements").getAsJsonObject().entrySet()) {
                val requirement = Requirement.valueOf(e.getKey());
                Map<String, Double> map = GsonUtility.getGsonMap(e.getValue(),
                        new TypeToken<Map<String, Double>>(){}.getType());

                requirements.put(requirement, map);
            }
            val completed = new EnumMap<Requirement, Map<String, Double>>(Requirement.class);
            for (val r : requirements.keySet())
                completed.put(r, new HashMap<>());

            return new Quest(name, localizedName, start, during, completion, honeyReward, itemReward, requirements, completed);
        }

    }

}
