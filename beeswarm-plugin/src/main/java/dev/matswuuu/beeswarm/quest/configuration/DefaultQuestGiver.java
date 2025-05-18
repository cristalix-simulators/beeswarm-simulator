package dev.matswuuu.beeswarm.quest.configuration;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.reward.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Value;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.*;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultQuestGiver extends QuestGiver {

    /**
     * key - номер задания
     */
    NavigableMap<Integer, QuestProperties> quests;

    public record QuestProperties(List<Reward> reward,
                                  SequencedSet<QuestRequirement> possibleRequirements) {

    }

}
