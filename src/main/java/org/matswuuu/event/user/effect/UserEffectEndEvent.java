package org.matswuuu.event.user.effect;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEffectEndEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    EffectContainer effectContainer;

    public UserEffectEndEvent(User user, EffectContainer effectContainer) {
        super(user);
        this.effectContainer = effectContainer;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}