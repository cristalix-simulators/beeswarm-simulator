package dev.matswuuu.beeswarm.quest.data;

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

    public int getCompletedQuestsAmount(String bearName) {
        return completedQuests.getOrDefault(bearName, 0);
    }

    public void raiseCompletedQuestAmount(String bearName) {
        completedQuests.compute(bearName, (_, v) -> v == null ? 1 : v + 1);
    }

    /**
     * @return Список квестов, которые завершились
     */
    public List<QuestData> completeQuests(QuestRequirement requirement, Map<String, Double> map) {
        var completedQuests = new ArrayList<QuestData>();
        for (var quest : currentQuests.values()) {
            var previousState = quest.getState();
            quest.complete(requirement, map);
            var currentState = quest.getState();

            if (previousState != currentState && currentState == QuestState.COMPLETED)
                completedQuests.add(quest);
        }
        return completedQuests;
    }

}
