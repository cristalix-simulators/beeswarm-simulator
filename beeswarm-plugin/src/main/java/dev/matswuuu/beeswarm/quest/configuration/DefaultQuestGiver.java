package dev.matswuuu.beeswarm.quest.configuration;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.reward.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultQuestGiver extends QuestGiver {

    Map<Integer, QuestProperties> quests;
    Set<QuestRequirement> possibleRequirements;

    public DefaultQuestGiver(String questKey,
                             Map<Integer, QuestProperties> quests,
                             Set<QuestRequirement> possibleRequirements) {
        super(questKey);
        this.quests = quests;
        this.possibleRequirements = possibleRequirements;
    }

    public record QuestProperties(int hardness,
                                  Reward reward,
                                  Set<QuestRequirement> possibleRequirements) {

    }

}
