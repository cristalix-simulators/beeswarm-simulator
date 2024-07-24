package dev.matswuuu.beeswarm.event.user.effect;

import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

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