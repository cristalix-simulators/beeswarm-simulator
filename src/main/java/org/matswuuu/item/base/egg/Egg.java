package org.matswuuu.item.base.egg;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.hive.bee.Bee;
import org.matswuuu.item.AbstractItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Egg extends AbstractItem implements InventoryItem {

    Bee.Rarity rarity;

    public Egg(String name, String localizedName, String description, String rarity) {
        super(name, localizedName, description);
        this.rarity = Bee.Rarity.valueOf(rarity);
    }

}
