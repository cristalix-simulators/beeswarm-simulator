package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

public class ItemAddEvent extends ItemEvent {

    public ItemAddEvent(InventoryItem item) {
        super(item);
    }

}
