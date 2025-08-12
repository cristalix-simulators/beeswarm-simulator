package dev.matswuuu.beeswarm.restart.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PreRestartEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
