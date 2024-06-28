package org.matswuuu.event.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.quest.BearQuest;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserStartNewQuestEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    BearQuest quest;

    public UserStartNewQuestEvent(User user, BearQuest quest) {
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