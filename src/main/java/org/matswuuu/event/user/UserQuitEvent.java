package org.matswuuu.event.user;

import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.data.User;

public class UserQuitEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserQuitEvent(User user) {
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
