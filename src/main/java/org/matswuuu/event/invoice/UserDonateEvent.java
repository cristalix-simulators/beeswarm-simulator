package org.matswuuu.event.invoice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import org.matswuuu.event.UserEvent;
import org.matswuuu.field.FlowerBlock;
import org.matswuuu.user.User;
import ru.cristalix.core.invoice.TransactionCategory;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class UserDonateEvent extends UserEvent {

    public static final HandlerList handlers = new HandlerList();

    String name;
    TransactionCategory category;
    int amount;

    public UserDonateEvent(User user, String name, TransactionCategory category, int amount) {
        super(user);
        this.name = name;
        this.category = category;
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
