package dev.matswuuu.beeswarm.event.user.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericField;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.HandlerList;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemAmountChangeEvent<T extends AbstractItem> extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    @GenericField
    T item;

    @NonFinal
    long amount;

    public ItemAmountChangeEvent(User user, T item, long amount) {
        super(user);
        this.item = item;
        this.amount = amount;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

}
