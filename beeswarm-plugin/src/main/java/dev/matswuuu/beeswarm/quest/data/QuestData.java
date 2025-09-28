package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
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
    Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Long>> requirements;
    Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Double>> completedRequirements;

    @NonFinal
    QuestState state = QuestState.IN_PROGRESS;

    @PersistenceCreator
    public QuestData(String name, Collection<Reward> reward, Map<dev.matswuuu.beeswarm.data.quest.QuestRequirement, Map<String, Long>> requirements) {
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

    public void costyl() {
        for (var e : requirements.entrySet()) {
            var map = e.getValue();
            for (Map.Entry<String, Long> e2 : map.entrySet()) {
                var v = Math.min(90_000_000L, e2.getValue());
                map.put(e2.getKey(), v);
            }
        }

        if (state != QuestState.FINISHED) {
            updateState();
        }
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

    public void complete(QuestRequirement requirement, Map<String, Double> map) {
        if (state != QuestState.IN_PROGRESS ||
                !requirements.containsKey(requirement)) return;

        var completed = completedRequirements.computeIfAbsent(requirement, _ -> new HashMap<>());

        for (var key : requirements.get(requirement).keySet()) {
            if (map.containsKey(key)) {
                var value = map.get(key) + completed.getOrDefault(key, 0D);
                completed.put(key, Math.max(value, 0));
            }
        }

        updateState();
    }

}
