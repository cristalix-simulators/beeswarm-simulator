package dev.matswuuu.beeswarm.quest.configuration;

import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.reward.configuration.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;
import java.util.NavigableMap;
import java.util.SequencedSet;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultQuestGiver extends QuestGiver {

    /**
     * Key - номер задания
     */
    NavigableMap<Integer, QuestProperties> quests;

    public record QuestProperties(List<Reward> reward,
                                  SequencedSet<QuestRequirement> possibleRequirements) {

    }

}
