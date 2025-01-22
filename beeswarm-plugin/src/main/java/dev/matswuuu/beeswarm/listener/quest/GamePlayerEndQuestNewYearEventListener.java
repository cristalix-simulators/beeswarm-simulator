package dev.matswuuu.beeswarm.listener.quest;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.RewardUserEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GamePlayerEndQuestNewYearEventListener {

    @GenericEventHandler
    public void onEvent(UserEndQuestEvent event) {
        var user = event.getGamePlayer();
        var quest = event.getQuest();
        if (!quest.getName().equals("new-year-2025-quest-6")) return;

        var limitedItems = user.getLimitedItemsPurchased();

        Map<String, Long> itemReward;
        if (limitedItems.containsKey(ItemName.CERTAIN_EGG_FLOWER)) {
            itemReward = Map.of(ItemName.TICKET, 500L);
        } else {
            itemReward = Map.of(ItemName.CERTAIN_EGG_FLOWER, 1L);
            limitedItems.put(ItemName.CERTAIN_EGG_FLOWER, 1L);
        }

        new RewardUserEvent(user, I18N.BEESWARM_QUEST_GOT_REWARD)
                .setItems(itemReward)
                .callEvent();

    }

}
