package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.payload.RemoveQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.UpdateQuestPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UpdateQuestPayloadListener implements PayloadListener<UpdateQuestPayload> {

    QuestService questService;

    @Override
    public Class<UpdateQuestPayload> getObjectType() {
        return UpdateQuestPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_UPDATE;
    }

    @Override
    public void onMessageReceived(UpdateQuestPayload payload) {
        val progressMap = payload.getProgressMap();
        for (val e : progressMap.entrySet()) {
            val questKey = e.getKey();
            val progress = e.getValue();
            questService.updateQuest(questKey, progress);
        }
    }

}
