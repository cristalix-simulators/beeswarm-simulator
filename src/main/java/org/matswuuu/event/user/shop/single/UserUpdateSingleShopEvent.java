package org.matswuuu.event.user.shop.single;

import org.bukkit.event.HandlerList;
import org.matswuuu.shop.single.AbstractSingleShop;
import org.matswuuu.user.data.User;

public class UserUpdateSingleShopEvent extends SingleShopEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserUpdateSingleShopEvent(User user, AbstractSingleShop shop) {
        super(user, shop);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
