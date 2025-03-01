package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;

public class RemoveItemEvent extends ItemEvent {

    public RemoveItemEvent(AbstractItem item) {
        super(item);
    }

}
