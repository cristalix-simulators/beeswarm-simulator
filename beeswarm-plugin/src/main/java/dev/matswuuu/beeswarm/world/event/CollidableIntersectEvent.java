package dev.matswuuu.beeswarm.world.event;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.Collidable;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CollidableIntersectEvent extends GamePlayerEvent<User> {

    private static final HandlerList handlers = new HandlerList();

    Collidable collidable;

    public CollidableIntersectEvent(User gamePlayer, Collidable collidable) {
        super(gamePlayer);
        this.collidable = collidable;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
