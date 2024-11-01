package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;

public class RemoveItemEvent extends ItemEvent {

    public RemoveItemEvent(InventoryItem item) {
        super(item);
    }

}
