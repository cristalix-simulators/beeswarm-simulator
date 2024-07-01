package org.matswuuu.event.user;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectPollenEvent extends UserEvent {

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
