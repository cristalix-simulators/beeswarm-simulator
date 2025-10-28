package dev.matswuuu.beeswarm.payload.inventory;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Value;
import lombok.experimental.FieldDefaults;

@Value
public class UpdateItemInventoryPayload {

    AbstractItem item;

}
