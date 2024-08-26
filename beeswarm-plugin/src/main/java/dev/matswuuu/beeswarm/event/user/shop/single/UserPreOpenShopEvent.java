package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import dev.matswuuu.beeswarm.user.data.User;
import org.bukkit.event.HandlerList;

public class UserPreOpenShopEvent<T extends AbstractShop> extends UserShopEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    public UserPreOpenShopEvent(User gamePlayer, T shop) {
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
