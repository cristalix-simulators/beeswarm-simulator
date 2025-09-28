package dev.matswuuu.beeswarm.item.payload;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import lombok.Value;

import java.util.List;
import java.util.Map;

@Value
public class OpenItemModificationMenuPayload {

    EquipableItem modifiableItem;
    List<ItemModifier> itemModifiers;

}
