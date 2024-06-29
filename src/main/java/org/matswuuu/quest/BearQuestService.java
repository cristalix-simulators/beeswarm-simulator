package org.matswuuu.quest;

import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.matswuuu.bear.AbstractBear;
import org.matswuuu.event.quest.UserEndQuestEvent;
import org.matswuuu.event.quest.UserStartQuestEvent;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.AdvancedModTransfer;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Service
@Slf4j
public class BearQuestService {

    UserRepository userRepository;

    public void startQuest(User user, AbstractBear bear, BearQuestData quest) {
        log.info("{}({}) started new quest {}",
                user.getPlayer().getName(), user.getId(), quest.getName());

        Wada.get().getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getStart())
                .build()
                .send(user.getPlayer());

        user.getQuests().putCurrentQuest(bear.getName(), quest);
        new UserStartQuestEvent(user, quest).callEvent();
    }

    public void completeQuests(User user, QuestRequirement requirement,
                               Map<String, Long> map) {
        user.getQuests().completeQuests(requirement, map);

        log.debug("user {}({}) completed quests with requirement {} and map {}",
                user.getPlayer().getName(), user.getId(), requirement, map);
    }


    public void endQuest(User user, AbstractBear bear, BearQuestData quest) {
        log.info("{}({}) ended quest {}",
                user.getPlayer().getName(), user.getId(), quest.getName());

        userRepository.changeHoneyAmount(user, quest.getHoneyReward());
        userRepository.changeItemAmount(user, quest.getItemReward());

        user.getQuests().raiseCompletedQuestAmount(bear.getName());

        Wada.get().getDialogModule().dialogBuilder()
                .title(quest.getLocalizedName())
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", quest.getCompletion())
                .build()
                .send(user.getPlayer());

        quest.setState(QuestState.FINISHED);

        new UserEndQuestEvent(user, quest).callEvent();

        new AdvancedModTransfer()
                .writeString(quest.getName())
                .send("bss:remove_quest", user);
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
