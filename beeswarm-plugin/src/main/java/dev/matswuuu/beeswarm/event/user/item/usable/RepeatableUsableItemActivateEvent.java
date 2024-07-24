package dev.matswuuu.beeswarm.event.user.item.usable;

import dev.matswuuu.beeswarm.event.user.item.ItemChangeAmountEvent;
import dev.matswuuu.beeswarm.item.craftable.usable.repeatable.RepeatableUsableItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

public class RepeatableUsableItemActivateEvent extends ItemChangeAmountEvent<RepeatableUsableItem> {

    public static final HandlerList handlers = new HandlerList();

    public RepeatableUsableItemActivateEvent(User user, RepeatableUsableItem item, int amount) {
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