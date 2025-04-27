package dev.matswuuu.beeswarm.celebration.event;

import dev.matswuuu.beeswarm.celebration.Celebration;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationStartEvent<T extends Celebration> extends Event {

    public static final HandlerList handlers = new HandlerList();

    T celebration;

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
