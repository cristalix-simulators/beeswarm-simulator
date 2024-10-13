package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class BearQuest {

    String name;
    String localizedName;
    String start;
    String during;
    String completion;
    long honeyReward;
    Map<String, Long> itemReward;
    Map<QuestRequirement, Map<String, Long>> requirements;

}
