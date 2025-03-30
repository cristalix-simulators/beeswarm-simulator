package dev.matswuuu.beeswarm.event.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeUnequippedEvent;
import dev.matswuuu.beeswarm.stat.Stative;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectEndEvent<T extends Stative> extends StativeUnequippedEvent<T> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    boolean cancelled;

    public EffectEndEvent(User user, Effect effect) {
        super(user, (T) effect.getContainer());
    }

    public EffectEndEvent(User user, T effect) {
        super(user, effect);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}