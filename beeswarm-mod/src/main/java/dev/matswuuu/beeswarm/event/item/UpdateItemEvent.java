package dev.matswuuu.beeswarm.event.item;

import dev.matswuuu.beeswarm.item.InventoryItem;

public class UpdateItemEvent extends ItemEvent {

    public UpdateItemEvent(InventoryItem item) {
        super(item);
    }

}
