package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.payload.AddQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.RemoveQuestPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class RemoveQuestPayloadListener implements PayloadListener<RemoveQuestPayload> {

    QuestService questService;

    @Override
    public Class<RemoveQuestPayload> getObjectType() {
        return RemoveQuestPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_REMOVE;
    }

    @Override
    public void onMessageReceived(RemoveQuestPayload payload) {
        val questKey = payload.getQuestKey();
        questService.removeQuest(questKey);
    }

}
