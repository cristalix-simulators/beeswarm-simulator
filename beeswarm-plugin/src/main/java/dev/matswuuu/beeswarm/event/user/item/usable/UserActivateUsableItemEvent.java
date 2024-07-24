package dev.matswuuu.beeswarm.event.user.item.usable;

import dev.matswuuu.beeswarm.event.user.item.ItemChangeAmountEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserActivateUsableItemEvent extends ItemChangeAmountEvent<UsableItem> {

    public static final HandlerList handlers = new HandlerList();

    public UserActivateUsableItemEvent(User user, UsableItem item, int amount) {
        super(user, item, amount);
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}