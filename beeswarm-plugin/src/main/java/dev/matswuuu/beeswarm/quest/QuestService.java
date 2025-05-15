package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cristalix.core.quest.Quest;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Set;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class QuestService {

    Set<QuestProvider<?>> questProviders;
    Wada wada;

    private QuestProvider getQuestProvider(String providerKey) {
        return questProviders.stream()
                .filter(questProvider -> questProvider.getKey().equals(providerKey))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown quest provider key: " + providerKey));
    }

    public void startQuest(User gamePlayer, QuestGiver questGiver) {
        var questKey = questGiver.getQuestKey();
        var questProvider = getQuestProvider(questKey);
        var questData = questProvider.getQuestData(gamePlayer, questGiver);
        gamePlayer.getQuests().putCurrentQuest(questKey, questData);

        new UserStartQuestEvent(gamePlayer, questData).callEvent();
        log.info("{} started new quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questData.getRequirements(), questData.getReward());

        var questGiverName = questGiver.getLocalizedName();
//        wada.getDialogModule().dialogBuilder()
//                .title(questGiverName)
//                .focused(true)
//                .addDialog(questData.getStart())
//                .onAnswer(_ -> {
//                    MessageUtil.sendMessage(gamePlayer, Color.LIGHT_GREEN,
//                            I18N.BEESWARM_QUEST_STARTED_NEW_QUEST, questGiverName);
//                })
//                .build()
//                .send(player);
    }

    public void endQuest() {

    }

}
