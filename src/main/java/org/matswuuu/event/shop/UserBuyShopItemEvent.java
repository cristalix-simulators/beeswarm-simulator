package org.matswuuu.event.shop;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserBuyShopItemEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    ShopItem item;

    public UserBuyShopItemEvent(User user, ShopItem item) {
        super(user);
        this.item = item;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
