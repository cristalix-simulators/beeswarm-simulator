package dev.matswuuu.beeswarm.event.user.hive;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserUseSlotItemEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    int index;
    AbstractItem item;
    int amount;
    AdvancedByteBuf data;

    public UserUseSlotItemEvent(User user, int index, AbstractItem item,
                                int amount, AdvancedByteBuf data) {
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
