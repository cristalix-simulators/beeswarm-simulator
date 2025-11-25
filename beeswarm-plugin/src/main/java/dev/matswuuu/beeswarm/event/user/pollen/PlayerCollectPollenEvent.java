package dev.matswuuu.beeswarm.event.user.pollen;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.flower.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.event.gameplayer.GamePlayerQuitEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectPollenEvent extends GamePlayerEvent<User> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    FlowerBlock flowerBlock;
    Field field;
    double pollen;

    @NonFinal
    boolean cancelled;

    public PlayerCollectPollenEvent(User user, FlowerBlock flowerBlock,
                                    Field field, double pollen) {
        super(user);
        this.flowerBlock = flowerBlock;
        this.field = field;
        this.pollen = pollen;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
