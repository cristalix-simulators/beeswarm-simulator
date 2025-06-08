package dev.matswuuu.beeswarm.event.user.field.sprout;

import dev.matswuuu.beeswarm.event.user.field.UserFieldEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.HandlerList;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSproutSpawnEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    Field field;
    Sprout sprout;

    public UserSproutSpawnEvent(User gamePlayer, Field field, Sprout sprout) {
        super(gamePlayer);
        this.field = field;
        this.sprout = sprout;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}