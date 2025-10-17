package dev.matswuuu.beeswarm.quest.data;

import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestMap {

    LinkedHashMap<String, QuestData> currentQuests = new LinkedHashMap<>();
    Map<String, Integer> completedQuests = new HashMap<>();

    public void putCurrentQuest(String questName, QuestData quest) {
        currentQuests.putFirst(questName, quest);
    }

    public QuestData getCurrentQuest(String questName) {
        return currentQuests.get(questName);
    }

    public int getCompletedQuestsAmount(String questKey) {
        return completedQuests.getOrDefault(questKey, 0);
    }

    public void raiseCompletedQuestAmount(String questKey) {
        completedQuests.merge(questKey, 1, Integer::sum);
    }

    public QuestData completeQuest(QuestData quest,
                                   QuestRequirement requirement,
                                   Map<String, Double> map,
                                   float progressMultiplier) {
        var previousState = quest.getState();
        quest.complete(requirement, map, progressMultiplier);
        var currentState = quest.getState();
        return previousState != currentState && currentState == QuestState.COMPLETED ? quest : null;
    }

    /**
     * @return Список квестов, которые завершились
     */
    public List<QuestData> completeQuests(QuestRequirement requirement,
                                          Map<String, Double> map,
                                          float progressMultiplier) {
        return currentQuests.values().stream()
                .map(questData -> completeQuest(questData, requirement, map, progressMultiplier))
                .filter(Objects::nonNull)
                .toList();
    }

}
