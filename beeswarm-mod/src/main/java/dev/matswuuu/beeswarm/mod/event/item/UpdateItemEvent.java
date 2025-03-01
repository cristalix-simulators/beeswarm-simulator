package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;

public class UpdateItemEvent extends ItemEvent {

    public UpdateItemEvent(AbstractItem item) {
        super(item);
    }

}
