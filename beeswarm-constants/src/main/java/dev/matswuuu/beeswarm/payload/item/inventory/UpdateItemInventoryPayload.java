package dev.matswuuu.beeswarm.payload.item.inventory;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Value
public class UpdateItemInventoryPayload {

    AbstractItem item;

}
