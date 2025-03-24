package dev.matswuuu.beeswarm.event.user.shop;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRequestShopItemUpdateEvent<T extends Shop>
        extends UserShopEvent<T> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    long honeyPrice = -1;

    boolean cancelled;

    public UserRequestShopItemUpdateEvent(User gamePlayer, T shop) {
        super(gamePlayer, shop);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public boolean isHoneyPriceSet() {
        return honeyPrice != -1;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
