package dev.matswuuu.beeswarm.event.user.hive;

import dev.matswuuu.beeswarm.event.user.item.ItemAmountChangeEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserUseSlotItemEvent<T extends AbstractItem> extends ItemAmountChangeEvent<T> {

    public static final HandlerList handlers = new HandlerList();

    int index;
    AdvancedByteBuf data;

    public UserUseSlotItemEvent(User user, T item, long amount,
                                int index, AdvancedByteBuf data) {
        super(user, item, amount);
        this.index = index;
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
