package org.matswuuu.structures.blender;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.CraftableItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderItem {

    long timeStarted = System.currentTimeMillis();
    long timeEnd;
    CraftableItem item;
    int amount;

    public BlenderItem(CraftableItem item, int amount) {
        this.item = item;
        this.amount = amount;
        this.timeEnd = timeStarted + amount * 1_000 * 60 * 5L;
    }

    public boolean isEnded() {
        return System.currentTimeMillis() >= timeEnd;
    }

}
