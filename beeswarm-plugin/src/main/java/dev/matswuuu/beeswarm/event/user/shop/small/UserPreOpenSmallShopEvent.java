package dev.matswuuu.beeswarm.event.user.shop.small;

import dev.matswuuu.beeswarm.event.user.shop.UserShopEvent;
import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

public class UserPreOpenSmallShopEvent<T extends AbstractSmallShop<?>> extends UserShopEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public UserPreOpenSmallShopEvent(User gamePlayer, T shop) {
        super(gamePlayer, shop);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
