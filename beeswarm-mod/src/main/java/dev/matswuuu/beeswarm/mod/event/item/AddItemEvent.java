package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.item.InventoryItem;

public class AddItemEvent extends ItemEvent {

    public AddItemEvent(InventoryItem item) {
        super(item);
    }

}
