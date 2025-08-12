package dev.matswuuu.beeswarm.event;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import org.bukkit.event.HandlerList;

public class BeeSwarmModLoadedEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    public BeeSwarmModLoadedEvent(User gamePlayer) {
        super(gamePlayer);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
