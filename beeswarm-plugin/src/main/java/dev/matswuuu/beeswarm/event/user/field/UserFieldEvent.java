package dev.matswuuu.beeswarm.event.user.field;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class UserFieldEvent extends GamePlayerEvent<User> {

    Field field;

    public UserFieldEvent(User gamePlayer, Field field) {
        super(gamePlayer);
        this.field = field;
    }

}