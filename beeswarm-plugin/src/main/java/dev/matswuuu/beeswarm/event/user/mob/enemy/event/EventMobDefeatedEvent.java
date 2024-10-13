package dev.matswuuu.beeswarm.event.user.mob.enemy.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMob;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public class EventMobDefeatedEvent<T extends EventMob> extends Event {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T mob;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}

