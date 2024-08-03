package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;

public class RemoveItemEvent extends ItemEvent {

    public RemoveItemEvent(InventoryItem item) {
        super(item);
    }

}
