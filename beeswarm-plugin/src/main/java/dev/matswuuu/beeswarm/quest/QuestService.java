package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.guide.GuideService;
import dev.matswuuu.beeswarm.quest.configuration.QuestConfiguration;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.payload.AddQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.RemoveQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.UpdateQuestPayload;
import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.message.MessageService;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.dialog.data.Dialog;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.cristalix.core.quest.Quest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@SuppressWarnings({"unchecked", "rawtypes"})
public class QuestService {

    RewardService rewardService;
    MessageService messageService;
    GuideService guideService;
    QuestConfiguration questConfiguration;
    Set<QuestProvider<?>> questProviders;
    Wada wada;

    public QuestData getQuestData(dev.matswuuu.beeswarm.quest.data.QuestData quest) {
        val requirements = new ArrayList<QuestData.Requirement>();
        for (val e : quest.getRequirements().entrySet()) {
            val requirement = e.getKey();
            val map = e.getValue();
            for (val e2 : map.entrySet()) {
                val key = e2.getKey();
                val required = e2.getValue();
                val completed = quest.getCompletedRequirements().getOrDefault(requirement, Map.of()).getOrDefault(key, 0D);
                val requirementData = QuestData.Requirement.builder()
                        .requirement(requirement)
                        .key(key)
                        .required(required)
                        .completed(completed)
                        .build();
                requirements.add(requirementData);
            }
        }

        return new QuestData(quest.getName(), requirements);
    }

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
            var dialog = Dialog.builder()
                    .title(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(questKey))
                    .focused(true)
                    .addDialogLine(I18N.BEESWARM_QUEST_NO_QUESTS)
                    .build();
            wada.getDialogManager().show(dialog, gamePlayer.getPlayer());
            return;
        }

        gamePlayer.getQuests().putCurrentQuest(questKey, questData);

        var payload = new AddQuestPayload(List.of(getQuestData(questData)));
        messageService.send(gamePlayer, MessageChannel.QUEST_ADD, payload);

        new UserStartQuestEvent(gamePlayer, questData).callEvent();
        log.info("{} started new quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, questData.getRequirements(), questData.getReward());

        var dialog = Dialog.builder()
                .title(questData.getLocalizedName())
                .focused(true)
                .addDialogLine(questData.getStartDialogue())
                .onPlayerChoice(_ ->
                    MessageUtil.sendMessage(
                            gamePlayer,
                            Palette.GREEN_LIGHT,
                            I18N.BEESWARM_QUEST_STARTED_NEW_QUEST,
                            I18NPattern.QUEST_GENITIVE_PATTERN.formatted(questKey)
                    )
                )
                .build();
        wada.getDialogManager().show(dialog, gamePlayer.getPlayer());
    }

    public void finishQuest(User gamePlayer, String questKey) {
        var questMap = gamePlayer.getQuests();
        questMap.raiseCompletedQuestAmount(questKey);
        var quest = questMap.getCurrentQuest(questKey);
        quest.setState(QuestState.FINISHED);

        var payload = new RemoveQuestPayload(questKey);
        messageService.send(gamePlayer, MessageChannel.QUEST_REMOVE, payload);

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
        var dialogue = Dialog.builder()
                .title(questData.getLocalizedName())
                .focused(true)
                .answerDelay(0)
                .addDialogLine(questData.getDuringDialogue())
                .build();
        wada.getDialogManager().show(dialogue, gamePlayer.getPlayer());
    }

    public void completeQuests(User gamePlayer, QuestRequirement requirement,
                               Map<String, Double> map) {
        var completedQuests = gamePlayer.getQuests().completeQuests(requirement, map);
        for (var quest : completedQuests) {
            MessageUtil.sendMessage(
                    gamePlayer,
                    Palette.GREEN_LIGHT,
                    I18N.BEESWARM_QUEST_COMPLETE,
                    I18NPattern.QUEST_GENITIVE_PATTERN.formatted(quest.getName())
            );

            if (gamePlayer.getGuideState().getIndex() == 6) {
                guideService.progress(gamePlayer, 0, 1);
            }
        }
    }

    @GenericEventHandler
    public void costyl2(GamePlayerInitializeEvent<User> event) {
        event.getGamePlayer().getQuests().getCurrentQuests().values().forEach(quest -> quest.costyl());
    }

}
