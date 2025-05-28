package dev.matswuuu.beeswarm.quest.configuration;

import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.reward.Reward;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SequencedSet;

@Jacksonized
@SuperBuilder
public class RandomQuestGiver extends SequencedQuestGiver {

}
