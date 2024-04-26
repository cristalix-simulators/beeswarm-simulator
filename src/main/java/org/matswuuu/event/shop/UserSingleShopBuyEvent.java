package org.matswuuu.event.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserSingleShopBuyEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    String name;

    public UserSingleShopBuyEvent(User user, String name) {
        super(user);
        this.name = name;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
