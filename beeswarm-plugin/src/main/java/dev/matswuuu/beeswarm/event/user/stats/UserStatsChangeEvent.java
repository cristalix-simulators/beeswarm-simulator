package dev.matswuuu.beeswarm.event.user.stats;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class UserStatsChangeEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Map<Stats, Double> stats;
    int multiplier;

    public UserStatsChangeEvent(User user, Map<Stats, Double> stats, int multiplier) {
        super(user);
        this.stats = stats;
        this.multiplier = multiplier;
    }

    public UserStatsChangeEvent(User user, Map<Stats, Double> stats) {
        this(user, stats, 1);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
