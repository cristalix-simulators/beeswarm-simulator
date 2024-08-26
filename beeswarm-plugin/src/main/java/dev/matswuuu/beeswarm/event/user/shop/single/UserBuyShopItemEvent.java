package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserBuyShopItemEvent<T extends AbstractShop> extends UserShopEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    String itemName;
    int amount;

    public UserBuyShopItemEvent(User gamePlayer, T shop,
                                String itemName, int amount) {
        super(gamePlayer, shop);
        this.itemName = itemName;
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
