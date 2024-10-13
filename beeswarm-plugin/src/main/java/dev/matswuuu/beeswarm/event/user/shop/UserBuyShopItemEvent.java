package dev.matswuuu.beeswarm.event.user.shop;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserBuyShopItemEvent<T extends AbstractShop> extends UserShopEvent<T> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    String itemName;
    long amount;

    @Setter
    @NonFinal
    boolean cancelled;

    public UserBuyShopItemEvent(User gamePlayer, T shop,
                                String itemName, long amount) {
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
