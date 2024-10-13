package dev.matswuuu.beeswarm.event.mob;

import dev.matswuuu.beeswarm.entity.mob.enemy.area.event.EventMob;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EventMobSpawnEvent<T extends EventMob> extends Event {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T mob;
    Location spawnLocation;
    String spawnMessage;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
