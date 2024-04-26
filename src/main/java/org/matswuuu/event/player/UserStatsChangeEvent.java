package org.matswuuu.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserStatsChangeEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    Stats stats;
    double value;

    public UserStatsChangeEvent(User user, Stats stats, double value) {
        super(user);
        this.stats = stats;
        this.value = value;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
