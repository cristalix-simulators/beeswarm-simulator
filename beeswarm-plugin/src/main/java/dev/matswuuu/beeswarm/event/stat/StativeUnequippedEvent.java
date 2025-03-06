package dev.matswuuu.beeswarm.event.stat;

import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StativeUnequippedEvent extends GamePlayerEvent<User> {

    Stative stative;

    public StativeUnequippedEvent(User gamePlayer, Stative stative) {
        super(gamePlayer);
        this.stative = stative;
    }

}
