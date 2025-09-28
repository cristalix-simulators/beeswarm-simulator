package dev.matswuuu.beeswarm.payload.item.modifier;

import lombok.Value;

@Value
public class SetItemModifierPayload {

    int slotIndex;
    String targetItemName;
    String modifierName;

}
