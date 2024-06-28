package org.matswuuu.quest;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestMap {

    Map<String, Quest> currentQuests = new LinkedHashMap<>();
    Map<String, Integer> completedQuests = new HashMap<>();

    public void putCurrentQuest(String questName, Quest quest) {
        currentQuests.put(questName, quest);
    }

    public Quest getCurrentQuest(String questName) {
        return currentQuests.get(questName);
    }

    public int getCompletedQuestsAmount(String bearName) {
        return completedQuests.get(bearName);
    }

    public void raiseCompletedQuestAmount(String bearName) {
        completedQuests.compute(bearName, (_, v) -> v == null ? 1 : v + 1);
    }

    public void completeQuests(QuestRequirement requirement, Map<String, Long> map) {
        for (var quest : currentQuests.values())
            quest.complete(requirement, map);
    }

}
