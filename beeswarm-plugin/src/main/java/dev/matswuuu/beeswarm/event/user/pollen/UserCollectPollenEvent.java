package dev.matswuuu.beeswarm.event.user.pollen;

import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerQuitEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectPollenEvent extends GamePlayerQuitEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    FlowerBlock flowerBlock;
    double pollen;

    public UserCollectPollenEvent(User user, FlowerBlock flowerBlock, double pollen) {
        super(user);
        this.flowerBlock = flowerBlock;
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
