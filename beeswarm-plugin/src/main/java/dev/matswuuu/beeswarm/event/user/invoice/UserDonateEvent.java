package dev.matswuuu.beeswarm.event.user.invoice;

import dev.matswuuu.beeswarm.invoice.InvoiceElement;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.HandlerList;
import ru.cristalix.core.invoice.TransactionCategory;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserDonateEvent extends GamePlayerEvent<User> {

    public static final HandlerList handlers = new HandlerList();

    InvoiceElement element;
    int amount;

    public UserDonateEvent(User gamePlayer, InvoiceElement element, int amount) {
        super(gamePlayer);
        this.element = element;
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
