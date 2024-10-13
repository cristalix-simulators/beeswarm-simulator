package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.item.InventoryItem;

public class UpdateItemEvent extends ItemEvent {

    public UpdateItemEvent(InventoryItem item) {
        super(item);
    }

}
