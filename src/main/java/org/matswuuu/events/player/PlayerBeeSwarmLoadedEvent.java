package org.matswuuu.events.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerBeeSwarmLoadedEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    public PlayerBeeSwarmLoadedEvent(Player who) {
        super(who);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
}
