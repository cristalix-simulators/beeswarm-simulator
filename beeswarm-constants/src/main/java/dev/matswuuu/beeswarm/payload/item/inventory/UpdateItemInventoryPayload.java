package dev.matswuuu.beeswarm.payload.item.inventory;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Value;

@Value
public class UpdateItemInventoryPayload {

    AbstractItem item;

}
