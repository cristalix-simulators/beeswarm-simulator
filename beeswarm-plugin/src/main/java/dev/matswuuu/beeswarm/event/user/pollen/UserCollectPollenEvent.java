package dev.matswuuu.beeswarm.event.user.pollen;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectPollenEvent extends GamePlayerQuitEvent<User> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    FlowerBlock flowerBlock;
    Field field;
    double pollen;

    @Setter
    @NonFinal
    boolean cancelled;

    public UserCollectPollenEvent(User user, FlowerBlock flowerBlock,
                                  Field field, double pollen) {
        super(user);
        this.flowerBlock = flowerBlock;
        this.field = field;
        this.pollen = pollen;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
