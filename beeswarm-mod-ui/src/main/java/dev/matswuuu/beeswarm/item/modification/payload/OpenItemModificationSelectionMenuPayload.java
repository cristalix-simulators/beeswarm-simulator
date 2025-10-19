package dev.matswuuu.beeswarm.item.modification.payload;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import lombok.Value;

import java.util.Map;

@Value
public class OpenItemModificationSelectionMenuPayload {

    Map<EquipmentKey, EquipableItem> equipmentMap;

}
