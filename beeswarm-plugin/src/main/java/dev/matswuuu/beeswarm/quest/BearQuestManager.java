package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.bear.AbstractBear;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.booster.Booster;

import java.util.Map;

@Component
@Slf4j
public class BearQuestManager {

    public void startQuest(User user, AbstractBear bear, BearQuestData questData) {
        var player = user.getPlayer();
        log.info("{}({}) started new quest {}",
                player.getName(), user.getId(), questData.getName());

        var localizedName = questData.getLocalizedName();
        Wada.get().getDialogModule().dialogBuilder()
                .title(localizedName)
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", questData.getStart())
                .onAnswer(_ ->
                        I18n.sendTranslatableMessage(
                                player, I18N.BEESWARM_QUEST_STARTED_NEW_QUEST, localizedName))
                .build()
                .send(player);

        user.getQuests().putCurrentQuest(bear.getName(), questData);
        new UserStartQuestEvent(user, questData).callEvent();
    }

    public void completeQuests(User user, QuestRequirement requirement,
                               Map<String, Long> map) {
        var completedQuests = user.getQuests().completeQuests(requirement, map);

        for (var quest : completedQuests) {
            I18n.sendTranslatableMessage(
                    user, I18N.BEESWARM_QUEST_COMPLETED_QUEST, quest.getLocalizedName());
        }
    }


    public void endQuest(User user, AbstractBear bear, BearQuestData quest) {
        log.info("{}({}) ended quest {}",
                user.getPlayer().getName(), user.getId(), quest.getName());

        user.getQuests().raiseCompletedQuestAmount(bear.getName());

        Wada.get().getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .onAnswer(_ ->
                        new RewardUserEvent(user, I18N.BEESWARM_QUEST_GOT_REWARD)
                                .setHoney(quest.getHoneyReward())
                                .setItems(quest.getItemReward())
                                .callEvent())
                .build()
                .send(user.getPlayer());

        quest.setState(QuestState.FINISHED);
        new UserEndQuestEvent(user, quest).callEvent();
    }

    public void showDuring(Player player, BearQuestData quest) {
        Wada.get().getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build()
                .send(player);
    }

}
