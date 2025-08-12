package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.bee.data.Bee;
import dev.matswuuu.beeswarm.data.item.ItemCategory;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Egg extends AbstractItem implements InventoryItem {

    Bee.Rarity rarity;

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.EGG;
    }

}
