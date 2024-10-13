package dev.matswuuu.beeswarm.event.user.item.shopitem;

import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserEquipShopItemEvent<T extends AbstractShopItem> extends UserStatsChangeEvent {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T currentItem;
    T previousItem;

    public UserEquipShopItemEvent(User user, T currentItem, T previousItem) {
        super(user, currentItem.getBuffs(), 1);
        this.currentItem = currentItem;
        this.previousItem = previousItem;
    }

    public UserEquipShopItemEvent(User user, T currentItem) {
        this(user, currentItem, null);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}