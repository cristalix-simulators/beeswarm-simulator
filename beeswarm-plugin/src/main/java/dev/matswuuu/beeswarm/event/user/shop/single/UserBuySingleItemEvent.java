package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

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
