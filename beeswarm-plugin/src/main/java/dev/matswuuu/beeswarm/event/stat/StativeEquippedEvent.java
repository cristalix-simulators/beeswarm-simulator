package dev.matswuuu.beeswarm.event.stat;

import dev.matswuuu.beeswarm.stat.Stative;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StativeEquippedEvent<T extends Stative> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T stative;

    public StativeEquippedEvent(User gamePlayer, T stative) {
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
