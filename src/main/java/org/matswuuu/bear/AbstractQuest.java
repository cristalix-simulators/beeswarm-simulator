package org.matswuuu.bear;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractQuest {

    String name;
    String localizedName;
    Map<Quest.Requirement, Map<String, Double>> allRequirements;
    Map<Quest.Requirement, Map<String, Double>> allCompleted = new EnumMap<>(Quest.Requirement.class);

    @Setter
    @NonFinal
    Quest.State state;

    public AbstractQuest(String name, String localizedName,
                         Map<Quest.Requirement, Map<String, Double>> allRequirements) {
        this.name = name;
        this.localizedName = localizedName;
        this.allRequirements = allRequirements;

        for (val e : allRequirements.entrySet()) {
            val map = new HashMap<String, Double>();
            for (val e1 : e.getValue().entrySet())
                map.put(e1.getKey(), 0.0);

            allCompleted.put(e.getKey(), map);
        }
    }

    public AdvancedModTransfer getData() {
        val data = new AdvancedModTransfer()
                .writeString(name)
                .writeString(localizedName)
                .writeInt(allRequirements.size());

        for (val v : allRequirements.values())
            for (val e1 : v.entrySet())
                data.writeString(e1.getKey()).writeDouble(e1.getValue());

        for (val v : allCompleted.values())
            for (val e1 : v.entrySet())
                data.writeString(e1.getKey()).writeDouble(e1.getValue());

        return data;
    }

    private Quest.State checkState() {
        for (val e : allRequirements.entrySet()) {
            val requirement = e.getKey();

            val completed = allCompleted.get(requirement);
            for (val e1 : e.getValue().entrySet()) {
                val key = e1.getKey();
                if (!completed.containsKey(key) ||
                        (completed.get(key) < e1.getValue())) return Quest.State.IN_PROGRESS;
            }
        }

        return Quest.State.COMPLETED;
    }

    public void complete(Quest.Requirement requirement, Map<String, Double> map) {
        if ((state != Quest.State.IN_PROGRESS) ||
                !allRequirements.containsKey(requirement)) return;

        for (val e : allRequirements.entrySet()) {
            val r = e.getKey();
            if (r != requirement) continue;

            val required = e.getValue();
            val completed = allCompleted.get(r);

            for (val e1 : required.entrySet()) {
                val key = e1.getKey();
                if (!map.containsKey(key)) continue;

                completed.merge(key, map.get(key), Double::sum);
            }
        }

        state = checkState();
    }

}
