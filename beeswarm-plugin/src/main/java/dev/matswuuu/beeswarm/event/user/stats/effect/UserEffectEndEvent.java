package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEffectEndEvent<T extends EffectContainer> extends UserEffectEvent<T> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    boolean cancelled;

    public UserEffectEndEvent(User user, Map<Stats, Float> buffs, int multiplier, T effect) {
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