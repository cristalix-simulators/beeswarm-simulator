package dev.matswuuu.beeswarm.item.craftable.usable;

import dev.matswuuu.beeswarm.item.InventoryItem;

public interface UsableItem extends InventoryItem {

    @Override
    default InventoryItem.Category getCategory() {
        return InventoryItem.Category.USABLE;
    }

}
