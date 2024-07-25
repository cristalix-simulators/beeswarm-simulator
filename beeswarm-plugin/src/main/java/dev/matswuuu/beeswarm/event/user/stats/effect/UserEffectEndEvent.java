package dev.matswuuu.beeswarm.event.user.stats.effect;

import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEffectEndEvent<T extends EffectContainer> extends UserEffectEvent {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T effectContainer;

    public UserEffectEndEvent(User user, T effectContainer) {
        super(user, effectContainer.getAmount() * -1, effectContainer.getEffect());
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