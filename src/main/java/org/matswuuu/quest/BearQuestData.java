package org.matswuuu.quest;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BearQuestData implements Quest {

    String name;
    Map<QuestRequirement, Map<String, Long>> completedRequirements = new HashMap<>();

    @NonFinal
    QuestState state;

    @Override
    public void complete(QuestRequirement requirement, Map<String, Long> map) {
        if (state != QuestState.IN_PROGRESS || !requirements.containsKey(requirement)) return;

        for (var e : requirements.entrySet()) {
            var r = e.getKey();
            if (r != requirement) continue;

            completedRequirements.putIfAbsent(r, new HashMap<>());
            var completed = completedRequirements.get(r);

            for (var key : e.getValue().keySet()) {
                if (!map.containsKey(key)) continue;
                completed.merge(key, map.get(key), Long::sum);
            }
        }

        for (var e : requirements.entrySet()) {
            var r = e.getKey();

            var completed = completedRequirements.get(r);
            for (var e1 : e.getValue().entrySet()) {
                if (completed.get(e1.getKey()) < e1.getValue()) {
                    state = QuestState.IN_PROGRESS;
                    return;
                }
            }
        }

        state = QuestState.COMPLETED;
    }

}
