package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.bear.AbstractBear;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearQuestManager {

    UserRepository userRepository;
    Wada wada;

    public void startQuest(User user, AbstractBear bear, BearQuestData questData) {
        log.debug("{}({}) started new quest {}",
                user.getPlayer().getName(), user.getId(), questData.getName());

        wada.getDialogModule().dialogBuilder()
                .title(questData.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", questData.getStart())
                .build()
                .send(user.getPlayer());

        user.getQuests().putCurrentQuest(bear.getName(), questData);
        new UserStartQuestEvent(user, questData).callEvent();
    }

    public void completeQuests(User user, QuestRequirement requirement,
                               Map<String, Long> map) {
        user.getQuests().completeQuests(requirement, map);

        log.debug("user {}({}) completed quests with requirement {} and map {}",
                user.getPlayer().getName(), user.getId(), requirement, map);
    }


    public void endQuest(User user, AbstractBear bear, BearQuestData quest) {
        log.debug("{}({}) ended quest {}",
                user.getPlayer().getName(), user.getId(), quest.getName());

        userRepository.changeHoneyAmount(user, quest.getHoneyReward());
        userRepository.changeItemAmount(user, quest.getItemReward());

        user.getQuests().raiseCompletedQuestAmount(bear.getName());

        wada.getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build()
                .send(user.getPlayer());

        quest.setState(QuestState.FINISHED);

        new UserEndQuestEvent(user, quest).callEvent();
        ModTransferManager.get().send("bss:remove_quest", user, quest.getName());
    }

    public void showDuring(Player player, BearQuestData quest) {
        wada.getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getDuring())
                .build()
                .send(player);
    }

}
