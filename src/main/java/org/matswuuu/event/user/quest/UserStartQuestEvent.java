package org.matswuuu.event.user.quest;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.quest.data.BearQuestData;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserStartQuestEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    BearQuestData quest;

    public UserStartQuestEvent(User user, BearQuestData quest) {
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