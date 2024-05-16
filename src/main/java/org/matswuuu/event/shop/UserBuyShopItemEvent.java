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
public class UserBuyShopItemEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    AbstractSingleShop shop;
    int amount;

    public UserBuyShopItemEvent(User user, AbstractSingleShop shop, int amount) {
        super(user);
        this.shop = shop;
        this.amount = amount;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
