package org.matswuuu.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BearQuest implements Quest {

    String name;
    String localizedName;
    Map<QuestRequirement, Map<String, Long>> requirements;
    Map<QuestRequirement, Map<String, Long>> completedRequirements = new HashMap<>();
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Integer> itemReward;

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
