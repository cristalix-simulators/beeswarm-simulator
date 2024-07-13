package org.matswuuu.event.user.item.shopitem;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEquipShopItemEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    AbstractShopItem item;

    public UserEquipShopItemEvent(User user, AbstractShopItem item) {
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