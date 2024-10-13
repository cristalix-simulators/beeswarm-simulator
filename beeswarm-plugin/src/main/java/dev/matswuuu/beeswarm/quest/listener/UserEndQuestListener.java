package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.event.user.task.quest.UserEndQuestEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class UserEndQuestListener {

    @GenericEventHandler
    public void onUserEndQuest(UserEndQuestEvent event) {
        new UserCompleteTaskEvent(event.getGamePlayer(), QuestRequirement.COMPLETE_QUEST, 1L).callEvent();
    }

}
