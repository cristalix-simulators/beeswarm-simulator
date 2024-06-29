package org.matswuuu.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestMap {

    Map<String, BearQuestData> currentQuests = new LinkedHashMap<>();
    Map<String, Integer> completedQuests = new HashMap<>();

    public void putCurrentQuest(String questName, BearQuestData quest) {
        currentQuests.put(questName, quest);
    }

    public BearQuestData getCurrentQuest(String questName) {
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
