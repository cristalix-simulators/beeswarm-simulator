package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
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
@RequiredArgsConstructor(onConstructor_ = @PersistenceCreator)
public class BearQuestData {

    String name;
    String localizedName;
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Long> itemReward;
    Map<QuestRequirement, Map<String, Long>> requirements;
    Map<QuestRequirement, Map<String, Double>> completedRequirements;

    @NonFinal
    QuestState state = QuestState.IN_PROGRESS;

    public static BearQuestData fromQuest(BearQuest bearQuest) {
        var name = bearQuest.getName();
        var lowerName = name.toLowerCase();
        var localizedName = I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(lowerName);
        var start = I18NPattern.QUEST_START_PATTERN.formatted(lowerName);
        var during = I18NPattern.QUEST_DURING_PATTERN.formatted(lowerName);
        var completion = I18NPattern.QUEST_COMPLETION_PATTERN.formatted(lowerName);

        return new BearQuestData(
                name,
                localizedName,
                start,
                during,
                completion,
                bearQuest.getHoneyReward(),
                bearQuest.getItemReward(),
                bearQuest.getRequirements(),
                new HashMap<>()
        );
    }

    public void complete(QuestRequirement requirement, Map<String, Double> map) {
        if (state != QuestState.IN_PROGRESS ||
                !requirements.containsKey(requirement)) return;

        completedRequirements.putIfAbsent(requirement, new HashMap<>());
        var completed = completedRequirements.get(requirement);

        for (var key : requirements.get(requirement).keySet())
            if (map.containsKey(key)) completed.merge(key, map.get(key), Double::sum);

        for (var e : requirements.entrySet()) {
            var r = e.getKey();
            var c = completedRequirements.get(r);
            if (c == null) return;

            for (var e2 : e.getValue().entrySet()) {
                var key = e2.getKey();
                if (!c.containsKey(key) || c.get(key) < e2.getValue()) {
                    state = QuestState.IN_PROGRESS;
                    return;
                }
            }
        }

        state = QuestState.COMPLETED;
    }

}
