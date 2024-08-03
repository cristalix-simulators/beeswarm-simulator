package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

public class UserEffectStartEvent<T extends EffectContainer> extends UserEffectEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public UserEffectStartEvent(User user, T effectContainer) {
        super(user, 1, effectContainer);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
