package dev.matswuuu.beeswarm.event.user.mob;

import dev.matswuuu.beeswarm.entity.mob.AbstractMob;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractMobEvent<T extends AbstractMob<?>> extends GamePlayerEvent<User> {

    @GenericField
    T mob;

    public AbstractMobEvent(User gamePlayer, T mob) {
        super(gamePlayer);
        this.mob = mob;
    }

}
