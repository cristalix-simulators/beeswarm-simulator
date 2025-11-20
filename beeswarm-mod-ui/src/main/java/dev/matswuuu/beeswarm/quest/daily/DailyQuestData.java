package dev.matswuuu.beeswarm.quest.daily;

import lombok.Value;

@Value
public class DailyQuestData {

    String id;
    String requirement;
    int requiredValue;
    int xpReward;

}
