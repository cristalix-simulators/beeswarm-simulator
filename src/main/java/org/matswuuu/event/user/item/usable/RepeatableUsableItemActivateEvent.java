package org.matswuuu.event.user.item.usable;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.item.craftable.usable.repeatable.RepeatableUsableItem;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RepeatableUsableItemActivateEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    RepeatableUsableItem item;

    public RepeatableUsableItemActivateEvent(User user, RepeatableUsableItem item) {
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