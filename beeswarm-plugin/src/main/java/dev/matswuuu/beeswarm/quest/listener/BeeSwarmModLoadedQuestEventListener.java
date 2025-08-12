package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.payload.AddQuestPayload;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import dev.matswuuu.sprukkit.message.MessageService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmModLoadedQuestEventListener
        implements BukkitEventListener<BeeSwarmModLoadedEvent> {

    QuestService questService;
    MessageService messageService;

    @Override
    public void onEvent(BeeSwarmModLoadedEvent event) {
        var gamePlayer = event.getGamePlayer();

        var quests = new ArrayList<QuestData>();
        for (var quest : gamePlayer.getQuests().getCurrentQuests().sequencedValues()) {
            if (quest.getState() == QuestState.FINISHED) continue;
            quests.add(questService.getQuestData(quest));
        }

        var payload = new AddQuestPayload(quests);
        messageService.send(gamePlayer, MessageChannel.QUEST_ADD, payload);
    }

}
