package dev.matswuuu.beeswarm.quest.data;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestMap {

    LinkedHashMap<String, BearQuestData> currentQuests = new LinkedHashMap<>();
    Map<String, Integer> completedQuests = new HashMap<>();

    public void putCurrentQuest(String questName, BearQuestData quest) {
        currentQuests.putFirst(questName, quest);
    }

    public BearQuestData getCurrentQuest(String questName) {
        return currentQuests.get(questName);
    }

    public int getCompletedQuestsAmount(String bearName) {
        var amount = completedQuests.get(bearName);
        return amount == null ? 1 : amount;
    }

    public void raiseCompletedQuestAmount(String bearName) {
        completedQuests.compute(bearName, (_, v) -> v == null ? 1 : v + 1);
    }

    public void completeQuests(QuestRequirement requirement, Map<String, Long> map) {
        for (var quest : currentQuests.values())
            quest.complete(requirement, map);
    }

}
