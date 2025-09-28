package dev.matswuuu.beeswarm.item.equipable.payload;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Value;

import java.util.Collection;

@Value
public class UpdateEquipmentPayload {

    Collection<AbstractItem> equipment;

}
