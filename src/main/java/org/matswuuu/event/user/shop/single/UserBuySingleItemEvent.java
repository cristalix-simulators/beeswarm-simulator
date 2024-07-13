package org.matswuuu.event.user.shop.single;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.shop.single.AbstractSingleShop;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserBuySingleItemEvent extends SingleShopEvent {

    public static final HandlerList handlers = new HandlerList();

    int amount;

    public UserBuySingleItemEvent(User user, AbstractSingleShop shop, int amount) {
        super(user, shop);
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
