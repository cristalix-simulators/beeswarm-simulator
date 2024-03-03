package org.matswuuu.structures.blender;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.matswuuu.item.craftable.CraftableItem;

@Getter
@RequiredArgsConstructor
public class BlenderItem {
    private final long started = System.currentTimeMillis();

    private final CraftableItem item;
    private final int amount;
}
