package dev.matswuuu.beeswarm.item.modifier.payload;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.Value;

import java.util.Map;

@Value
public class OpenItemModificationSelectionMenuPayload {

    Map<EquipmentKey, AbstractItem> equipmentMap;

}
