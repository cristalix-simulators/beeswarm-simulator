package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.item.InventoryItem;

public class RemoveItemEvent extends ItemEvent {

    public RemoveItemEvent(InventoryItem item) {
        super(item);
    }

}
