package dev.matswuuu.beeswarm.mod.event.item;

import dev.matswuuu.beeswarm.mod.item.InventoryItem;
import dev.matswuuu.sprukkit.mod.event.AbstractEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@RequiredArgsConstructor
public class ItemEvent extends AbstractEvent {

    InventoryItem item;

}
