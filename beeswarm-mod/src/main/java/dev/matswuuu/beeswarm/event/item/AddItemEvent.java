package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;

public class AddItemEvent extends ItemEvent {

    public AddItemEvent(InventoryItem item) {
        super(item);
    }

}
