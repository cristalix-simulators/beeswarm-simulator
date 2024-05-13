package org.matswuuu.event;

import org.bukkit.event.HandlerList;
import org.matswuuu.user.User;

public class UserJoinEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserJoinEvent(User user) {
        super(user);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
