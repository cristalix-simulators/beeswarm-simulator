package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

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
