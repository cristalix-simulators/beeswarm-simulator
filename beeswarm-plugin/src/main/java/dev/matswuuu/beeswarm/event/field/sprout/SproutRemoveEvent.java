package dev.matswuuu.beeswarm.event.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SproutRemoveEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    Field field;
    Sprout sprout;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
