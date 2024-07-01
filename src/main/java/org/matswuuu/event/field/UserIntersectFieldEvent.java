package org.matswuuu.event.field;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.Field;
import org.matswuuu.user.data.User;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserIntersectFieldEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    Field field;
    boolean state;

    public UserIntersectFieldEvent(User user, Field field, boolean state) {
        super(user);
        this.field = field;
        this.state = state;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}