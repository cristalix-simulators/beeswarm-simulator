package dev.matswuuu.beeswarm.item.modification.payload;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.item.modifier.ItemModifier;
import lombok.Value;

import java.util.List;

@Value
public class OpenItemModificationMenuPayload {

    EquipableItem modifiableItem;
    List<ItemModifier> itemModifiers;
    boolean donateSlot;

}
