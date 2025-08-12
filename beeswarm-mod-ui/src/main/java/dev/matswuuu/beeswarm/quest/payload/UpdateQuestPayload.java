package dev.matswuuu.beeswarm.quest.payload;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class UpdateQuestPayload {

    // key - quest key
    // key2 - requirement id
    // value - progress
    Map<String, Map<String, Double>> progressMap;

}
