package dev.matswuuu.beeswarm.item.base.egg.certain;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CertainEgg extends AbstractItem implements InventoryItem {

    BeeType beeType;

    public CertainEgg(String name, String description, BeeType beeType) {
        super(name);
        this.localizedName = "beeswarm.item.certain-egg.localized-name";
        this.inventoryLocalizedName = "beeswarm.item.certain-egg.inventory-localized-name";
        this.description = description;
        this.beeType = beeType;
    }

}
