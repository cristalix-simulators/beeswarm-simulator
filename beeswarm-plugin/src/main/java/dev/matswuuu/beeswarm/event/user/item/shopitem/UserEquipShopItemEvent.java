package dev.matswuuu.beeswarm.event.user.item.shopitem;

import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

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