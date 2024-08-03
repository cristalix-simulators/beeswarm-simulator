package dev.matswuuu.beeswarm.event.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SproutPopEvent extends SproutRemoveEvent {

    public static final HandlerList handlers = new HandlerList();

    public SproutPopEvent(Field field, Sprout sprout) {
        super(field, sprout);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
