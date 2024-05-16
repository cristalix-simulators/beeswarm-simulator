package org.matswuuu.event.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.shop.single.AbstractSingleShop;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserLoadSingleShopEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    AbstractSingleShop shop;

    public UserLoadSingleShopEvent(User user, AbstractSingleShop shop) {
        super(user);
        this.shop = shop;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
