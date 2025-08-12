package dev.matswuuu.beeswarm.quest.payload;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import lombok.Value;

import java.util.List;

@Value
public class AddQuestPayload {

    List<QuestData> quests;

}
