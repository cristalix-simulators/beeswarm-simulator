package dev.matswuuu.beeswarm.payload.inventory;

import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.Value;

@Value
public class OpenEquipmentModalPayload {

    EquipmentKey equipmentKey;

}
