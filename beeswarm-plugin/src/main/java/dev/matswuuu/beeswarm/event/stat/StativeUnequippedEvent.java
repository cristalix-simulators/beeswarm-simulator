package dev.matswuuu.beeswarm.event.stat;

import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StativeUnequippedEvent<T extends Stative> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T stative;

    public StativeUnequippedEvent(User gamePlayer, T stative) {
        super(gamePlayer);
        this.stative = stative;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
