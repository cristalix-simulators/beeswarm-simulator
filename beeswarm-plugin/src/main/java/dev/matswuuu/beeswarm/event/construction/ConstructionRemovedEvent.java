package dev.matswuuu.beeswarm.event.construction;

import dev.matswuuu.beeswarm.data.world.construction.WorldConstruction;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConstructionRemovedEvent extends Event {

    public static final HandlerList handlers = new HandlerList();

    WorldConstruction construction;
    RemoveCause cause;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public enum RemoveCause {
        INTERSECTION,
        CUSTOM
    }

}
