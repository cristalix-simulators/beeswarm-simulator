package dev.matswuuu.beeswarm.data.item.egg;

import dev.matswuuu.beeswarm.data.entity.bee.BeeRarity;
import dev.matswuuu.beeswarm.data.item.inventoriable.InventoryItem;
import dev.matswuuu.beeswarm.data.item.inventoriable.ItemCategory;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@ToString(callSuper = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Egg extends InventoryItem {

    BeeRarity rarity;

    @Override
    public ItemCategory getCategory() {
        return ItemCategory.EGG;
    }

}
