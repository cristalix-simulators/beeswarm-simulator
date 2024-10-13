package dev.matswuuu.beeswarm.event.field.sprout;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.sprout.Sprout;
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
