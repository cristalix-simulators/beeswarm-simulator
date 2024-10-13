package dev.matswuuu.beeswarm.event.user.shop.small;

import dev.matswuuu.beeswarm.event.user.shop.UserShopEvent;
import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;

import java.util.Map;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserRequestSmallShopLoadEvent<T extends AbstractSmallShop<?>> extends UserShopEvent<T> implements Cancellable {

    public static final HandlerList handlers = new HandlerList();

    long honeyPrice = -1;
    Map<String, Long> itemPrice = Map.of();

    @Accessors(chain = false)
    boolean cancelled;

    public UserRequestSmallShopLoadEvent(User gamePlayer, T shop) {
        super(gamePlayer, shop);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public boolean isDataSet() {
        return honeyPrice != -1;
    }

}
