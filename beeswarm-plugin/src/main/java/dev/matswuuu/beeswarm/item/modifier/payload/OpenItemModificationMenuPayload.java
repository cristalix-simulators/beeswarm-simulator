package dev.matswuuu.beeswarm.item.modifier.payload;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.Value;

import java.util.Collection;
import java.util.List;

@Value
public class OpenItemModificationMenuPayload {

    AbstractItem modifiableItem;
    Collection<AbstractItem> itemModifiers;
    boolean donateSlot;

}
