package dev.matswuuu.beeswarm.event.user.mob;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserIntersectEntityBBEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    UUID mobUuid;
    boolean intersects;

    public UserIntersectEntityBBEvent(User user, UUID mobUuid, boolean intersects) {
        super(user);
        this.mobUuid = mobUuid;
        this.intersects = intersects;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
