package dev.matswuuu.beeswarm.quest.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.Map;

@JsonPayload
@Value
public class UpdateQuestPayload {

    // key - quest key
    // key2 - requirement id
    // value - progress
    Map<String, Map<String, Double>> progressMap;

}
