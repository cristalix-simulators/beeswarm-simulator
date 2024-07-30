package dev.matswuuu.beeswarm.item.base.egg;

import dev.matswuuu.beeswarm.hive.bee.Bee;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Egg extends AbstractItem implements InventoryItem {

    Bee.Rarity rarity;

    public Egg(String name, String rarity) {
        super(name);
        this.rarity = Bee.Rarity.valueOf(rarity);
    }

}
