package org.matswuuu.event.user;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.structures.WorldData;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserChangedWorldEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    WorldData previousWorld;
    WorldData currentWorld;

    public UserChangedWorldEvent(User user, WorldData previousWorld, WorldData currentWorld) {
        super(user);
        this.previousWorld = previousWorld;
        this.currentWorld = currentWorld;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
