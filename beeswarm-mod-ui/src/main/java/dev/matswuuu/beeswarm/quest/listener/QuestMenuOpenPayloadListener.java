package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.payload.QuestMenuOpenPayload;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class QuestMenuOpenPayloadListener implements PayloadListener<QuestMenuOpenPayload> {

    QuestService questService;

    @Override
    public Class<QuestMenuOpenPayload> getObjectType() {
        return QuestMenuOpenPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.QUEST_MENU_OPEN;
    }

    @Override
    public void onMessageReceived(QuestMenuOpenPayload payload) {
        questService.openMenu();
    }

}
