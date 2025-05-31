package dev.matswuuu.beeswarm.quest.listener;

import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.bukkit.event.EventPriority;
import org.springframework.stereotype.Component;

@Component
public class GamePlayerInitializeLogInQuestEventListener
        implements BukkitEventListener<GamePlayerInitializeEvent<User>> {

    @Override
    public EventPriority getPriority() {
        return EventPriority.MONITOR;
    }

    @Override
    public void onEvent(GamePlayerInitializeEvent<User> event) {
        new UserCompleteTaskEvent(event.getGamePlayer(), QuestRequirement.LOG_IN, 1).callEvent();
    }

}
