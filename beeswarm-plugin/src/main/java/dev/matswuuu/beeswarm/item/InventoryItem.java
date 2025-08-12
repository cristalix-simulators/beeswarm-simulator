package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.data.item.ItemCategory;

public interface InventoryItem {

    default ItemCategory getCategory() {
        return ItemCategory.OTHER;
    }

}
