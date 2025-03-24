package dev.matswuuu.beeswarm.bear.quest.data;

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

    long honeyReward;
    Map<String, Long> itemReward;
    Map<String, Float> statsReward;

    Map<QuestRequirement, Map<String, Long>> requirements;
    Map<QuestRequirement, Map<String, Double>> completedRequirements;

    @NonFinal
    QuestState state = QuestState.IN_PROGRESS;

    public static BearQuestData fromQuest(BearQuest bearQuest) {
        return new BearQuestData(
                bearQuest.name(),
                bearQuest.honeyReward(),
                bearQuest.itemReward(),
                bearQuest.statsReward(),
                bearQuest.requirements(),
                new HashMap<>()
        );
    }

    public String getLocalizedName() {
        return I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String getStart() {
        return I18NPattern.QUEST_START_PATTERN.formatted(name.toLowerCase());
    }

    public String getDuring() {
        return I18NPattern.QUEST_DURING_PATTERN.formatted(name.toLowerCase());
    }

    public String getCompletion() {
        return I18NPattern.QUEST_COMPLETION_PATTERN.formatted(name.toLowerCase());
    }

    public void complete(QuestRequirement requirement, Map<String, Double> map) {
        if (state != QuestState.IN_PROGRESS ||
                !requirements.containsKey(requirement)) return;

        completedRequirements.putIfAbsent(requirement, new HashMap<>());
        var completed = completedRequirements.get(requirement);

        for (var key : requirements.get(requirement).keySet()) {
            if (map.containsKey(key)) {
                var value = map.get(key) + completed.getOrDefault(key, 0D);
                completed.put(key, Math.max(value, 0));
            }
        }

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
