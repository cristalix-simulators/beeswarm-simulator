package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerEndQuestListener {

    @GenericEventHandler
    public void onUserEndQuest(UserEndQuestEvent event) {
        var gamePlayer = event.getGamePlayer();
        var limitedItems = gamePlayer.getLimitedItemsPurchased();
        var quest = event.getQuest();
        var name = quest.getName();
        switch (name) {
            case "cupid" -> limitedItems.merge("certain-egg-love", 1L, Long::sum);
            case "easter-bunny" -> limitedItems.merge("certain-egg-easter", 1L, Long::sum);
        }

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.COMPLETE_QUEST, 1L).callEvent();
    }

}
