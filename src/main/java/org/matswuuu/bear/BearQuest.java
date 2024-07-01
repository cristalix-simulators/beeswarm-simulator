package org.matswuuu.bear;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.matswuuu.quest.data.QuestRequirement;

import java.util.HashMap;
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
    Map<String, Integer> itemReward;
    Map<QuestRequirement, Map<String, Long>> requirements;

}
