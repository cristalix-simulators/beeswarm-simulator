package org.matswuuu.bear.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractQuest {

    String name;
    String localizedName;
    Map<Quest.Requirement, Map<String, Long>> allRequirements;
    Map<Quest.Requirement, Map<String, Long>> allCompleted;

    @Setter
    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public AbstractQuest(String name, String localizedName,
                         Map<Quest.Requirement, Map<String, Long>> allRequirements) {
        this.name = name;
        this.localizedName = localizedName;
        this.allRequirements = allRequirements;

        this.allCompleted = new EnumMap<>(Quest.Requirement.class);
        for (val e : allRequirements.entrySet()) {
            val map = new HashMap<String, Long>();
            for (val e1 : e.getValue().entrySet())
                map.put(e1.getKey(), 0L);

            allCompleted.put(e.getKey(), map);
        }
    }

    public AbstractQuest(String name, String localizedName,
                         Map<Quest.Requirement, Map<String, Long>> allRequirements,
                         Map<Quest.Requirement, Map<String, Long>> allCompleted) {
        this.name = name;
        this.localizedName = localizedName;
        this.allRequirements = allRequirements;
        this.allCompleted = allCompleted;
    }

    protected void updateState() {
        for (val e : allRequirements.entrySet()) {
            val requirement = e.getKey();

            val completed = allCompleted.get(requirement);
            for (val e1 : e.getValue().entrySet()) {
                if (completed.get(e1.getKey()) < e1.getValue()) {
                    state = Quest.State.IN_PROGRESS;
                    return;
                }
            }
        }

        state = Quest.State.COMPLETED;
    }

    public void complete(Quest.Requirement requirement, Map<String, Long> map) {
        if ((state != Quest.State.IN_PROGRESS) ||
                !allRequirements.containsKey(requirement)) return;

        for (val e : allRequirements.entrySet()) {
            val r = e.getKey();
            if (r != requirement) continue;

            val required = e.getValue();
            val completed = allCompleted.get(r);

            for (val key : required.keySet()) {
                if (!map.containsKey(key)) continue;

                completed.merge(key, map.get(key), Long::sum);
            }
        }

        updateState();
    }

}