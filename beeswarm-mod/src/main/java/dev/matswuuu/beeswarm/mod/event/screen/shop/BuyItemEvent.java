package dev.matswuuu.beeswarm.mod.event.screen.shop;

import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyItemEvent extends AbstractEvent {

    String itemName;
    long amount;

    public BuyItemEvent(String itemName, long amount) {
        this.itemName = itemName;
        this.amount = amount;
    }

    public BuyItemEvent(String itemName) {
        this(itemName, 1);
    }

    public long getAmount() {
        return Math.max(1, amount);
    }

}
