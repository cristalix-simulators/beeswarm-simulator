package dev.matswuuu.beeswarm.event.sprinkler;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.item.sprinkler.ServerSprinkler;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GamePlayerPlaceSprinklerEvent extends GamePlayerEvent<User> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    final ServerSprinkler sprinkler;

    Field field;
    FlowerBlock flowerBlock;

    boolean cancelled;

    public GamePlayerPlaceSprinklerEvent(User gamePlayer, ServerSprinkler sprinkler) {
        super(gamePlayer);
        this.sprinkler = sprinkler;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
