package dev.matswuuu.beeswarm.event.user.task.quest;

import dev.matswuuu.beeswarm.quest.data.QuestData;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserStartQuestEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    QuestData quest;

    public UserStartQuestEvent(User user, QuestData quest) {
        super(user);
        this.quest = quest;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}