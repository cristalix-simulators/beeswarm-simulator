package dev.matswuuu.beeswarm.bear;

import dev.matswuuu.beeswarm.I18NPattern;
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

    public BearQuest(String name,
                     String localizedName,
                     String start,
                     String during,
                     String completion,
                     long honeyReward,
                     Map<String, Long> itemReward,
                     Map<QuestRequirement, Map<String, Long>> requirements) {
        this.name = name;
        this.localizedName = localizedName == null ?
                I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(name) : localizedName;
        this.start = start == null ?
                I18NPattern.QUEST_START_PATTERN.formatted(name) : start;
        this.during = during == null ?
                I18NPattern.QUEST_DURING_PATTERN.formatted(name) : during;
        this.completion = completion == null ?
                I18NPattern.QUEST_COMPLETION_PATTERN.formatted(name) : completion;
        this.honeyReward = honeyReward;
        this.itemReward = itemReward;
        this.requirements = requirements;
    }

}
