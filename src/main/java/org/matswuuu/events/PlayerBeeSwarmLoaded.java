package org.matswuuu.events;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerBeeSwarmLoaded extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    public PlayerBeeSwarmLoaded(Player who) {
        super(who);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}
