package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class UserEffectEvent<T extends EffectContainer> extends UserStatsChangeEvent {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T effect;

    public UserEffectEvent(User user, Map<Stats, Float> buffs, int multiplier, T effect) {
        super(user, buffs, multiplier);
        this.effect = effect;
    }

    public UserEffectEvent(User user, int multiplier, T effect) {
        this(user, effect.getBuffs(), multiplier, effect);
    }

    @SuppressWarnings("unchecked")
    public UserEffectEvent(User user, int multiplier, Effect effect) {
        this(user, multiplier, (T) effect.getContainer());
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
