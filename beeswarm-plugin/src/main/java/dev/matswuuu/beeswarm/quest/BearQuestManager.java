package dev.matswuuu.beeswarm.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.bear.AbstractBear;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserStartQuestEvent;
import dev.matswuuu.beeswarm.quest.data.BearQuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.quest.data.QuestState;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.util.I18n;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.entity.Player;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;

import java.util.ArrayList;
import java.util.Map;

@Component
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BearQuestManager {

    UserRepository userRepository;
    Wada wada;

    public void startQuest(User user, AbstractBear bear, BearQuestData questData) {
        var player = user.getPlayer();
        log.debug("{}({}) started new quest {}",
                player.getName(), user.getId(), questData.getName());

        var localizedName = questData.getLocalizedName();
        wada.getDialogModule().dialogBuilder()
                .title(localizedName)
                .focused(true)
                .delayBeforeAnswer(0)
                .addDialog("\uE09A", questData.getStart())
                .build()
                .send(player);

        I18n.sendTranslatableMessage(player, I18N.BEESWARM_QUEST_STARTED_NEW_QUEST, localizedName);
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
        var player = user.getPlayer();
        log.debug("{}({}) ended quest {}",
                player.getName(), user.getId(), quest.getName());

        var rewardComponents = new ArrayList<BaseComponent>();

        var honeyReward = quest.getHoneyReward();
        if (honeyReward > 0) {
            userRepository.changeHoneyAmount(user, honeyReward);
            rewardComponents.add(new TranslatableComponent(
                    I18n.of(I18N.BEESWARM_QUEST_GOT_REWARD_ITEM, I18N.BEESWARM_HONEY, Utils.formatNumber(honeyReward)))
            );
        }

        var itemReward = quest.getItemReward();
        if (itemReward != null) {
            for (var e : quest.getItemReward().entrySet()) {
                var amount = e.getValue();
                var item = userRepository.changeItemAmount(user, e.getKey(), amount);

                rewardComponents.add(new TranslatableComponent(
                        I18n.of(I18N.BEESWARM_QUEST_GOT_REWARD_ITEM, item.getLocalizedName(), Utils.formatNumber(amount)))
                );
            }
        }

        var components = new ComponentBuilder(
                new TranslatableComponent(I18N.BEESWARM_QUEST_GOT_REWARD))
                .append(rewardComponents.toArray(BaseComponent[]::new))
                .create();
        user.getPlayer().sendMessage(components);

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
