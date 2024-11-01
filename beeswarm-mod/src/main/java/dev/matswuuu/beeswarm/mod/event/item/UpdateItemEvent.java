package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;

public class UpdateItemEvent extends ItemEvent {

    public UpdateItemEvent(InventoryItem item) {
        super(item);
    }

}
