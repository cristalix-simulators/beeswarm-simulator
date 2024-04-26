package org.matswuuu.event.player;

import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.User;

public class UserBeeSwarmLoadedEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserBeeSwarmLoadedEvent(User user) {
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
