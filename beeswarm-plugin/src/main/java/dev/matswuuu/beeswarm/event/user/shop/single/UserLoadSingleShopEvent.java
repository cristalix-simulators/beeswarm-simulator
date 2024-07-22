package dev.matswuuu.beeswarm.event.user.shop.single;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserLoadSingleShopEvent extends SingleShopEvent {

    public static final HandlerList handlers = new HandlerList();

    public UserLoadSingleShopEvent(User user, AbstractSingleShop shop) {
        super(user, shop);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
