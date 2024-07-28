package dev.matswuuu.beeswarm.event.user.mob.enemy.event;

import dev.matswuuu.beeswarm.mob.enemymob.areamob.event.EventMob;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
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

