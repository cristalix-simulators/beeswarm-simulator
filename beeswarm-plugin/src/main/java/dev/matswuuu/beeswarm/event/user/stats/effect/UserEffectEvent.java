package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.user.listener.StatsChangeListener;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class UserEffectEvent extends UserStatsChangeEvent {

    public static final HandlerList handlers = new HandlerList();

    Effect effect;

    public UserEffectEvent(User user, int multiplier, Effect effect) {
        super(user, effect.getBuffs(), multiplier);
        this.effect = effect;
    }


    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
