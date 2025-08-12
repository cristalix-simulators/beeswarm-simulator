package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.payload.AddQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.QuestMenuOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AddQuestPayloadListener implements PayloadListener<AddQuestPayload> {

    QuestService questService;

    public Class<AddQuestPayload> getObjectType() {
        return AddQuestPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_ADD;
    }

    @Override
    public void onMessageReceived(AddQuestPayload payload) {
        for (val questData : payload.getQuests()) {
            questService.addQuest(questData);
        }
    }

}
