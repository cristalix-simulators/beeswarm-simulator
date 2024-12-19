package dev.matswuuu.beeswarm.event.user.stats;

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

    Map<String, Float> StatName;
    int multiplier;

    public UserStatsChangeEvent(User user, Map<String, Float> StatName, int multiplier) {
        super(user);
        this.StatName = StatName;
        this.multiplier = multiplier;
    }

    public UserStatsChangeEvent(User user, String stat, float value, int multiplier) {
        super(user);
        this.StatName = Map.of(stat, value);
        this.multiplier = multiplier;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
