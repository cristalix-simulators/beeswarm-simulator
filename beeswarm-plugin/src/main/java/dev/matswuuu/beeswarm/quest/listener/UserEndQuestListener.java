package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.stereotype.Component;

@Component
public class UserEndQuestListener {

    @GenericEventHandler
    public void onUserEndQuest(UserEndQuestEvent event) {
        new UserCompleteTaskEvent(event.getGamePlayer(), QuestRequirement.RAISE_BEE_LEVEL, 1L).callEvent();
    }

}
