package dev.matswuuu.beeswarm.payload.item.inventory;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import lombok.Value;

import java.util.List;

@Value
public class ResponseEquipmentModalPayload {

    String equipped;
    List<EquipableItem> items;

}
