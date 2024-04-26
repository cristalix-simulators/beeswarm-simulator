package org.matswuuu.event.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.effect.EffectContainer;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEffectEndsEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    EffectContainer effectContainer;

    public UserEffectEndsEvent(User user, EffectContainer effectContainer) {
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