package dev.matswuuu.beeswarm.bear.quest.service;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.bear.AbstractBear;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BearQuestManager {
    
    Wada wada;

    public void startQuest(User user, AbstractBear bear, QuestData questData) {
        var player = user.getPlayer();
        if (questData == null) {
            wada.getDialogModule().dialogBuilder()
                    .title(bear.getLocalizedName())
                    .focused(true)
                    .delayBeforeAnswer(1)
                    .addDialog(I18N.BEESWARM_QUEST_NO_QUESTS_AVAILABLE)
                    .build()
                    .send(player);
            return;
        }

        log.info("{}({}) started new quest {}",
                player.getName(), user.getId(), questData.getName());

        var localizedName = questData.getLocalizedName();
        wada.getDialogModule().dialogBuilder()
                .title(localizedName)
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog(questData.getStart())
                .onAnswer(_ ->
                        I18n.sendTranslatableMessage(
                                player, I18N.BEESWARM_QUEST_STARTED_NEW_QUEST, localizedName))
                .build()
                .send(player);

        user.getQuests().putCurrentQuest(bear.getName(), questData);
        new UserStartQuestEvent(user, questData).callEvent();
    }

    public void completeQuests(User user, QuestRequirement requirement,
                               Map<String, Double> map) {
        var completedQuests = user.getQuests().completeQuests(requirement, map);

        for (var quest : completedQuests) {
            I18n.sendTranslatableMessage(
                    user, I18N.BEESWARM_QUEST_COMPLETE, quest.getLocalizedName());
        }
    }


    public void endQuest(User gamePlayer, AbstractBear bear, QuestData quest) {
//        log.info("{}({}) ended quest {}",
//                gamePlayer.getPlayer().getName(), gamePlayer.getId(), quest.getName());
//
//        gamePlayer.getQuests().raiseCompletedQuestAmount(bear.getName());
//
//        var honeyReward = quest.getHoneyReward();
//        var itemReward = quest.getItemReward();
//
//        wada.getDialogModule().dialogBuilder()
//                .title(quest.getLocalizedName())
//                .focused(true)
//                .delayBeforeAnswer(0)
//                .addDialog(quest.getCompletion())
//                .onAnswer(player -> {
//                    ModTransferManager.get().send(MessageChannel.REWARD_SCREEN_OPEN, player,
//                            I18N.BEESWARM_ELEMENT_SCREEN_REWARD_RECEIVED_TITLE_COMPLETED_QUEST,
//                            honeyReward,
//                            itemReward == null ? Map.of() : itemReward
//                    );
//                })
//                .build()
//                .send(gamePlayer.getPlayer());
//
//        new RewardUserEvent(gamePlayer, I18N.BEESWARM_QUEST_GOT_REWARD)
//                .setHoney(honeyReward)
//                .setItems(itemReward)
//                .setConstantStats(quest.getStatsReward())
//                .callEvent();
//
//        quest.setState(QuestState.FINISHED);
//        new UserEndQuestEvent(gamePlayer, quest).callEvent();
    }

    public void showDuring(Player player, QuestData quest) {
        wada.getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog(quest.getDuring())
                .build()
                .send(player);
    }

}
