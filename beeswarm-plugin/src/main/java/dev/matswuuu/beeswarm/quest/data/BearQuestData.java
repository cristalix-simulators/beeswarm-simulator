package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.bear.BearQuest;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BearQuestData {

    String name;
    String localizedName;
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Long> itemReward;
    Map<QuestRequirement, Map<String, Long>> requirements;
    Map<QuestRequirement, Map<String, Long>> completedRequirements;

    @NonFinal
    QuestState state = QuestState.IN_PROGRESS;

    @PersistenceCreator
    public BearQuestData(String name, String localizedName, String start, String during,
                         String completion, long honeyReward, Map<String, Long> itemReward,
                         Map<QuestRequirement, Map<String, Long>> requirements,
                         Map<QuestRequirement, Map<String, Long>> completedRequirements) {
        this.name = name;
        this.localizedName = localizedName;
        this.start = start;
        this.during = during;
        this.completion = completion;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
        this.requirements = requirements;
        this.completedRequirements = completedRequirements;
    }

    public BearQuestData(BearQuest bearQuest) {
        this(bearQuest.getName(), bearQuest.getLocalizedName(), bearQuest.getStart(),
                bearQuest.getDuring(), bearQuest.getCompletion(), bearQuest.getHoneyReward(),
                bearQuest.getItemReward(), bearQuest.getRequirements(), new HashMap<>());
    }

    public void complete(QuestRequirement requirement, Map<String, Long> map) {
        if (state != QuestState.IN_PROGRESS || !requirements.containsKey(requirement)) return;

        for (var e : requirements.entrySet()) {
            var r = e.getKey();
            if (r != requirement) continue;

            completedRequirements.putIfAbsent(r, new HashMap<>());
            var completed = completedRequirements.get(r);

            for (var key : e.getValue().keySet())
                if (map.containsKey(key)) completed.merge(key, map.get(key), Long::sum);
        }

        for (var e : requirements.entrySet()) {
            var r = e.getKey();

            var completed = completedRequirements.get(r);
            for (var e2 : e.getValue().entrySet()) {
                var key = e2.getKey();
                if (completed.containsKey(key) && completed.get(key) < e2.getValue()) {
                    state = QuestState.IN_PROGRESS;
                    return;
                }
            }
        }

        state = QuestState.COMPLETED;
    }

}
