package org.matswuuu.event.structure;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.structures.Structure;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserPressStructureEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    Structure structure;

    public UserPressStructureEvent(User user, Structure structure) {
        super(user);
        this.structure = structure;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
