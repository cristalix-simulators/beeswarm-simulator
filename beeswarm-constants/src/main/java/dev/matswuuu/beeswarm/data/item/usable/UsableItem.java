package dev.matswuuu.beeswarm.data.item.usable;

import dev.matswuuu.beeswarm.data.item.inventoriable.Inventoriable;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;

public interface UsableItem extends Inventoriable {

    @Override
    default ItemCategory getCategory() {
        return ItemCategory.USABLE;
    }

}
