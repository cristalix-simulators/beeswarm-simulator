package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.configuration.QuestConfiguration;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.util.Color;

import java.util.Map;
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
                .orElseThrow(() -> new IllegalArgumentException("Unknown quest giver class: %s".formatted(questGiverClass)));
    }

    public void startQuest(User gamePlayer, String questKey) {
        var questGiver = getGuestGiver(questKey);
        var questProvider = getQuestProvider(questGiver.getClass());
        var questData = questProvider.getQuestData(gamePlayer, questGiver);

        if (questData == null) {
            var dialogue = wada.getDialogModule().dialogBuilder()
                    .title(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(questKey))
                    .focused(true)
                    .addDialog(I18N.BEESWARM_QUEST_NO_QUESTS)
                    .build();
            dialogue.send(gamePlayer.getPlayer());
            return;
        }

        gamePlayer.getQuests().putCurrentQuest(questKey, questData);

        new UserStartQuestEvent(gamePlayer, questData).callEvent();
        log.info("{} started new quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, questData.getRequirements(), questData.getReward());

        var dialogue = wada.getDialogModule().dialogBuilder()
                .title(questData.getLocalizedName())
                .focused(true)
                .addDialog(questData.getStartDialogue())
                .onAnswer(_ ->
                    MessageUtil.sendMessage(
                            gamePlayer,
                            Color.LIGHT_GREEN,
                            I18N.BEESWARM_QUEST_STARTED_NEW_QUEST,
                            I18NPattern.QUEST_GENITIVE_PATTERN.formatted(questKey)
                    )
                )
                .build();
        dialogue.send(gamePlayer.getPlayer());
    }

    public void finishQuest(User gamePlayer, String questKey) {
        var questMap = gamePlayer.getQuests();
        questMap.raiseCompletedQuestAmount(questKey);
        var quest = questMap.getCurrentQuest(questKey);
        quest.setState(QuestState.FINISHED);

        var reward = quest.getReward();
        rewardService.reward(gamePlayer,
                I18N.BEESWARM_CHAT_REWARD_QUEST_COMPLETE,
                I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_QUEST_COMPLETE,
                reward);

        new UserEndQuestEvent(gamePlayer, quest).callEvent();
        log.info("{} ended quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, quest.getRequirements(), reward);
    }

    public void showQuest(User gamePlayer, String questKey) {
        var questData = gamePlayer.getQuests().getCurrentQuest(questKey);
        var dialogue = wada.getDialogModule().dialogBuilder()
                .title(questData.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog(questData.getDuringDialogue())
                .build();
        dialogue.send(gamePlayer.getPlayer());
    }

    public void completeQuests(User gamePlayer, QuestRequirement requirement,
                               Map<String, Double> map) {
        var completedQuests = gamePlayer.getQuests().completeQuests(requirement, map);
        for (var quest : completedQuests) {
            MessageUtil.sendMessage(
                    gamePlayer,
                    Color.LIGHT_GREEN,
                    I18N.BEESWARM_QUEST_COMPLETE,
                    I18NPattern.QUEST_GENITIVE_PATTERN.formatted(quest.getName())
            );
        }
    }

    @GenericEventHandler
    public void costyl2(GamePlayerInitializeEvent<User> event) {
        event.getGamePlayer().getQuests().getCurrentQuests().values().forEach(quest -> quest.costyl());
    }

}
