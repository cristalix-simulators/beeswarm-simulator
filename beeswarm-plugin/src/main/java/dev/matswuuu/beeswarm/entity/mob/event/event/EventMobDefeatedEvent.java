package dev.matswuuu.beeswarm.entity.mob.event.event;

import dev.matswuuu.beeswarm.entity.mob.event.EventMob;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobDefeatedEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    EventMob mob;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}

