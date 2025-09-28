package dev.matswuuu.beeswarm.payload.item.modifier;

import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.Value;

@Value
public class RequestOpenModificationMenuPayload {

    EquipmentKey part;

}
