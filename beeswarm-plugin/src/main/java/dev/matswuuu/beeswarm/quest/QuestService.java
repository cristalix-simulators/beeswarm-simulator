package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.quest.configuration.QuestConfiguration;
import dev.matswuuu.beeswarm.quest.configuration.QuestGiver;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.quest.payload.AddQuestPayload;
import dev.matswuuu.beeswarm.quest.payload.RemoveQuestPayload;
import dev.matswuuu.beeswarm.quest.provider.QuestProvider;
import dev.matswuuu.beeswarm.quest.provider.progress.QuestProgressProvider;
import dev.matswuuu.beeswarm.reward.RewardService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.message.MessageService;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.component.dialog.data.Dialog;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@SuppressWarnings({"unchecked", "rawtypes"})
public class QuestService {

    Map<Class<? extends QuestGiver>, QuestProvider> questProviderMap = new HashMap<>();
    Map<QuestRequirement, QuestProgressProvider> progressProviderMap = new EnumMap<>(QuestRequirement.class);

    RewardService rewardService;
    MessageService messageService;
    GuideService guideService;
    QuestConfiguration questConfiguration;
    Wada wada;
    QuestUpdateProgressScheduled updateProgressScheduled;

    @Lazy
    public QuestService(RewardService rewardService,
                        MessageService messageService,
                        GuideService guideService,
                        QuestConfiguration questConfiguration,
                        Wada wada,
                        QuestUpdateProgressScheduled updateProgressScheduled,
                        Set<QuestProvider<?>> questProviders,
                        Set<QuestProgressProvider> progressProviders) {
        this.rewardService = rewardService;
        this.messageService = messageService;
        this.guideService = guideService;
        this.questConfiguration = questConfiguration;
        this.wada = wada;
        this.updateProgressScheduled = updateProgressScheduled;

        for (var questProvider : questProviders) {
            questProviderMap.put(questProvider.getHandleClass(), questProvider);
        }
        for (var questProgressProvider : progressProviders) {
            for (var questRequirement : questProgressProvider.getHandleRequirements()) {
                progressProviderMap.put(questRequirement, questProgressProvider);
            }
        }
    }

    public QuestData getQuestData(dev.matswuuu.beeswarm.quest.data.QuestData quest) {
        var requirements = new ArrayList<QuestData.Requirement>();
        for (var e : quest.getRequirements().entrySet()) {
            var requirement = e.getKey();
            var map = e.getValue();
            for (var e2 : map.entrySet()) {
                var key = e2.getKey();
                var required = e2.getValue();
                var completed = quest.getCompletedRequirements().getOrDefault(requirement, Map.of()).getOrDefault(key, 0D);
                var requirementData = QuestData.Requirement.builder()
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

    public dev.matswuuu.beeswarm.quest.data.QuestData giveQuest(User gamePlayer, String questKey) {
        var questGiver = getGuestGiver(questKey);
        var questProvider = questProviderMap.get(questGiver.getClass());
        var questData = questProvider.getQuestData(gamePlayer, questGiver);
        if (questData == null) return null;

        gamePlayer.getQuests().putCurrentQuest(questKey, questData);

        var payload = new AddQuestPayload(List.of(getQuestData(questData)));
        messageService.send(gamePlayer, MessageChannel.QUEST_ADD, payload);

        var requirements = questData.getRequirements();
        if (requirements.containsKey(QuestRequirement.DISCOVER_BEE_TYPE)) {
            updateProgress(gamePlayer, questData, QuestRequirement.DISCOVER_BEE_TYPE);
        }
        if (requirements.containsKey(QuestRequirement.RAISE_BEE_LEVEL)) {
            updateProgress(gamePlayer, questData, QuestRequirement.RAISE_BEE_LEVEL);
        }
        updateProgressScheduled.invalidateCache(gamePlayer.getId());

        log.info("{} started new quest '{}'. Requirements: {}, reward: {}",
                gamePlayer.getId(), questKey, requirements, questData.getReward());
        return questData;
    }

    public void startQuest(User gamePlayer, String questKey) {
        var questData = giveQuest(gamePlayer, questKey);
        Dialog dialog;
        if (questData == null) {
            dialog = Dialog.builder()
                    .title(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN.formatted(questKey))
                    .focused(true)
                    .addDialogLine(I18N.BEESWARM_QUEST_NO_QUESTS)
                    .build();
        } else {
            dialog = Dialog.builder()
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
        }
        wada.getDialogManager().show(dialog, gamePlayer.getPlayer());
    }

    public void finishQuest(User gamePlayer, String questKey) {
        var questMap = gamePlayer.getQuests();
        questMap.raiseCompletedQuestAmount(questKey);
        var quest = questMap.getCurrentQuest(questKey);
        quest.setState(QuestState.FINISHED);

        var payload = new RemoveQuestPayload(questKey);
        messageService.send(gamePlayer, MessageChannel.QUEST_REMOVE, payload);

        guideService.completeRequirement(gamePlayer, "complete-quest", 1);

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

    public void completeQuest(User gamePlayer,
                              dev.matswuuu.beeswarm.quest.data.QuestData questData,
                              QuestRequirement requirement,
                              Map<String, Double> map) {
        var progressMultiplier = gamePlayer.getStatMap().getValue(StatName.QUEST_PROGRESS);
        var quests = gamePlayer.getQuests();
        var completedQuest = quests.completeQuest(questData, requirement, map, progressMultiplier);
        if (completedQuest == null) return;

        MessageUtil.sendMessage(
                gamePlayer,
                Palette.GREEN_LIGHT,
                true,
                I18N.BEESWARM_QUEST_COMPLETE,
                I18NPattern.QUEST_GENITIVE_PATTERN.formatted(completedQuest.getName())
        );

        if (gamePlayer.hasPerk(Perk.AUTO_QUEST)) {
            finishQuest(gamePlayer, completedQuest.getName());
            MessageUtil.sendMessage(
                    gamePlayer,
                    Palette.GREEN_LIGHT,
                    true,
                    I18N.BEESWARM_QUEST_AUTO_FINISH,
                    I18NPattern.QUEST_GENITIVE_PATTERN.formatted(completedQuest.getName())
            );

            var newQuestData = giveQuest(gamePlayer, completedQuest.getName());
            if (newQuestData == null) {
                MessageUtil.sendMessage(
                        gamePlayer,
                        Palette.GREEN_LIGHT,
                        true,
                        I18N.BEESWARM_QUEST_AUTO_START,
                        I18NPattern.QUEST_GENITIVE_PATTERN.formatted(completedQuest.getName())
                );
            }
        }
    }

    public void completeQuests(User gamePlayer,
                               QuestRequirement requirement,
                               Map<String, Double> map) {
        var quests = gamePlayer.getQuests().getCurrentQuests().values();
        for (var quest : quests) {
            completeQuest(gamePlayer, quest, requirement, map);
        }
    }

    private void updateProgress(User gamePlayer,
                                dev.matswuuu.beeswarm.quest.data.QuestData questData,
                                QuestRequirement requirement) {
        var requirementMap = questData.getRequirements().get(requirement);
        if (requirementMap == null) return;

        var questMap = gamePlayer.getQuests();
        var progressProvider = progressProviderMap.get(requirement);
        var keys = requirementMap.keySet();
        for (var key : keys) {
            var progress = progressProvider.getProgress(gamePlayer, requirement, key);
            questMap.setProgress(questData, requirement, key, progress);
        }
    }

    public void updateProgress(User gamePlayer, QuestRequirement requirement) {
        var questMap = gamePlayer.getQuests();
        for (var questData : questMap.getCurrentQuests().values()) {
            updateProgress(gamePlayer, questData, requirement);
        }
    }

}
