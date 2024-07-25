package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

public class UserEffectStartEvent extends UserEffectEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserEffectStartEvent(User user, Effect effect) {
        super(user, 1, effect);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
