package org.matswuuu.quest.data;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.matswuuu.bear.BearQuest;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BearQuestData {

    String name;
    String localizedName;
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Integer> itemReward;
    Map<QuestRequirement, Map<String, Long>> requirements;
    Map<QuestRequirement, Map<String, Long>> completedRequirements = new HashMap<>();

    @NonFinal
    QuestState state;

    public BearQuestData(String name, String localizedName, String start, String during,
                         String completion, long honeyReward, Map<String, Integer> itemReward,
                         Map<QuestRequirement, Map<String, Long>> requirements) {
        this.name = name;
        this.localizedName = localizedName;
        this.start = start;
        this.during = during;
        this.completion = completion;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
        this.requirements = requirements;
    }

    public BearQuestData(BearQuest bearQuest) {
        this(bearQuest.getName(), bearQuest.getLocalizedName(), bearQuest.getStart(),
                bearQuest.getDuring(), bearQuest.getCompletion(), bearQuest.getHoneyReward(),
                bearQuest.getItemReward(), bearQuest.getRequirements());
    }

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
