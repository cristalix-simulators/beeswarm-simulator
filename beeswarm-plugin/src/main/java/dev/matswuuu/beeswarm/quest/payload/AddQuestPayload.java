package dev.matswuuu.beeswarm.quest.payload;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;

import java.util.List;

@JsonPayload
@Value
public class AddQuestPayload {

    List<QuestData> quests;

}
