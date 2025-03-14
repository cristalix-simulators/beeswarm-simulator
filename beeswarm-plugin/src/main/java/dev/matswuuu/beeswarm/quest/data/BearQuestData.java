package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.bear.BearQuest;
import dev.matswuuu.beeswarm.data.stat.Stative;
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
public class BearQuestData implements Stative {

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
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String getStart() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String getDuring() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    public String getCompletion() {
        return I18NPattern.ITEM_LOCALIZED_NAME_PATTERN.formatted(name.toLowerCase());
    }

    @Override
    public Map<String, Float> getStats() {
        return statsReward;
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
