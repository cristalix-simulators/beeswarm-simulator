package org.matswuuu.event.player;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserCollectPollenEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    double pollen;

    public UserCollectPollenEvent(User user, double pollen) {
        super(user);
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
