package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

public record BearQuest(String name,
                        long honeyReward,
                        Map<String, Long> itemReward,
                        Map<String, Float> statsReward,
                        Map<QuestRequirement, Map<String, Long>> requirements) {

}
