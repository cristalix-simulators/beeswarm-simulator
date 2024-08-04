package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

import java.util.Map;

public class UserEffectEndEvent<T extends EffectContainer> extends UserEffectEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public UserEffectEndEvent(User user, Map<Stats, Double> buffs, int multiplier, T effect) {
        super(user, buffs, multiplier, effect);
    }

    public UserEffectEndEvent(User user, T effect) {
        super(user, -1, effect);
    }

    public UserEffectEndEvent(User user, Effect effect) {
        super(user, -1, effect);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}