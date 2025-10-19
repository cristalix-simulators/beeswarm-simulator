package dev.matswuuu.beeswarm.payload.inventory;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import lombok.Value;

import java.util.List;

@Value
public class ResponseEquipmentModalPayload {

    List<EquipableItem> items;

}
