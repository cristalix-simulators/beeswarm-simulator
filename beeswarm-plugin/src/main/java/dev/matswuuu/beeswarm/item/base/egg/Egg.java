package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Egg extends AbstractItem implements InventoryItem {

    Bee.Rarity rarity;

    public Egg(String name, String localizedName, String description, String rarity) {
        super(name, localizedName, description);
        this.rarity = Bee.Rarity.valueOf(rarity);
    }

}
