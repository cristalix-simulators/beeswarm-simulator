package dev.matswuuu.beeswarm.quest.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

@JsonPayload
@Value
public class RemoveQuestPayload {

    String questKey;

}
