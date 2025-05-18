package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.configuration.QuestConfiguration;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Set;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class QuestService {

    RewardService rewardService;
    QuestConfiguration questConfiguration;
    Set<QuestProvider<?>> questProviders;
    Wada wada;

    private QuestGiver getGuestGiver(String questKey) {
        return questConfiguration.getGivers().get(questKey);
    }

    private QuestProvider getQuestProvider(Class<? extends QuestGiver> questGiverClass) {
        return questProviders.stream()
                .filter(questProvider -> questProvider.getHandleClass().equals(questGiverClass))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown quest giver class: " + questGiverClass));
    }

    public void startQuest(User gamePlayer, String questKey) {
        var questGiver = getGuestGiver(questKey);
        var questProvider = getQuestProvider(questGiver.getClass());
        var questData = questProvider.getQuestData(gamePlayer, questGiver);
        gamePlayer.getQuests().putCurrentQuest(questKey, questData);

        new UserStartQuestEvent(gamePlayer, questData).callEvent();
        log.info("{} started new quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, questData.getRequirements(), questData.getReward());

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

    public void endQuest(User gamePlayer, String questKey) {
        var quest = gamePlayer.getQuests().getCurrentQuest(questKey);
        quest.setState(QuestState.FINISHED);

        var reward = quest.getReward();
        rewardService.reward(gamePlayer,
                I18N.BEESWARM_CHAT_REWARD_QUEST_COMPLETE,
                I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_QUEST_COMPLETE,
                reward);

        new UserEndQuestEvent(gamePlayer, quest).callEvent();
        log.info("{} ended quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, quest.getRequirements(), reward);

//        rewardService.
    }

    public void showQuest(User gamePlayer, String questKey) {
//        var dialogue = wada.getDialogModule().dialogBuilder()
//                .title(quest.getLocalizedName())
//                .focused(true)
//                .delayBeforeAnswer(0)
//                .addDialog(quest.getDuring())
//                .build();
//        dialogue.send(gamePlayer.getPlayer());
    }

}
