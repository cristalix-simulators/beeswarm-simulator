package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.bear.AbstractBear;
import dev.matswuuu.beeswarm.event.user.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.wada.Wada;

import java.util.Map;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearQuestService {

    UserRepository userRepository;

    public void startQuest(User user, AbstractBear bear, BearQuestData questData) {
        log.info("{}({}) started new quest {}",
                user.getPlayer().getName(), user.getId(), questData.getName());

        Wada.get().getDialogModule().dialogBuilder()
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
