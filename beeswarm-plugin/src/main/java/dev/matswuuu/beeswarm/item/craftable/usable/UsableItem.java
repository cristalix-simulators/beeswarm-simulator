package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.data.item.ItemCategory;
import dev.matswuuu.beeswarm.item.InventoryItem;

public interface UsableItem extends InventoryItem {

    @Override
    default ItemCategory getCategory() {
        return ItemCategory.USABLE;
    }

}
