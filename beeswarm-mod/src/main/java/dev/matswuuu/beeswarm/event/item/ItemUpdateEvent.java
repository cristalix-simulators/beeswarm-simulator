package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

public class ItemUpdateEvent extends ItemEvent {

    public ItemUpdateEvent(InventoryItem item) {
        super(item);
    }

}
