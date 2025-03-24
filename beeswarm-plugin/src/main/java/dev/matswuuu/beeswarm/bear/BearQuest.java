package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.bear.quest.data.QuestRequirement;

import java.util.Map;

public record BearQuest(String name,
                        long honeyReward,
                        Map<String, Long> itemReward,
                        Map<String, Float> statsReward,
                        Map<QuestRequirement, Map<String, Long>> requirements) {

}
