package dev.matswuuu.beeswarm.event.user.field;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserIntersectFieldEvent extends UserFieldEvent {

    public static final HandlerList handlers = new HandlerList();

    boolean intersect;

    public UserIntersectFieldEvent(User gamePlayer, Field field, boolean intersect) {
        super(gamePlayer, field);
        this.intersect = intersect;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}