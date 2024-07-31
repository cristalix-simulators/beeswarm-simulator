package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;

public class ItemRemoveEvent extends ItemEvent {

    public ItemRemoveEvent(InventoryItem item) {
        super(item);
    }

}
