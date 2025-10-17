package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.data.reward.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.data.annotation.PersistenceCreator;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @PersistenceCreator)
public class QuestData {

    String name;
    Collection<Reward> reward;
    Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Double>> requirements;
    Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Double>> completedRequirements;

    @NonFinal
    QuestState state = QuestState.IN_PROGRESS;

    @PersistenceCreator
    public QuestData(String name, Collection<Reward> reward, Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Double>> requirements) {
        this.name = name;
        this.reward = reward;
        this.requirements = requirements;
        this.completedRequirements = new HashMap<>();
    }

    public String getLocalizedName() {
        return I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(name);
    }

    public String getStartDialogue() {
        return I18NPattern.QUEST_START_PATTERN.formatted(name);
    }

    public String getDuringDialogue() {
        return I18NPattern.QUEST_DURING_PATTERN.formatted(name);
    }

    private void updateState() {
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

    public void complete(QuestRequirement requirement,
                         Map<String, Double> map,
                         float progressMultiplier) {
        if (state != QuestState.IN_PROGRESS ||
                !requirements.containsKey(requirement)) return;

        var completed = completedRequirements.computeIfAbsent(requirement, _ -> new HashMap<>());

        for (var key : requirements.get(requirement).keySet()) {
            if (map.containsKey(key)) {
                var value = map.get(key) * progressMultiplier + completed.getOrDefault(key, 0D);
                completed.put(key, Math.max(value, 0));
            }
        }

        updateState();
    }

}
