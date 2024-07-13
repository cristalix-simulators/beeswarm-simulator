package org.matswuuu.event.user.hive;

import dev.matswuuu.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.modtransfer.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.data.User;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserUseSlotItemEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    int index;
    AbstractItem item;
    int amount;
    AdvancedModTransfer data;

    public UserUseSlotItemEvent(User user, int index, AbstractItem item,
                                int amount, AdvancedModTransfer data) {
        super(user);
        this.index = index;
        this.item = item;
        this.amount = amount;
        this.data = data;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
