package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;

public class AddItemEvent extends ItemEvent {

    public AddItemEvent(AbstractItem item) {
        super(item);
    }

}
