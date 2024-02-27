package org.matswuuu.structures.blender;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.matswuuu.item.ingredients.craftable.Craftable;

@Getter
@RequiredArgsConstructor
public class BlenderItem {
    private final long started = System.currentTimeMillis();

    private final Craftable item;
    private final int amount;
}
