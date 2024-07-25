package dev.matswuuu.beeswarm.item.craftable;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItem extends AbstractItem implements InventoryItem {

    Map<String, Integer> cost;

    public CraftableItem(String name, String localizedName, String description,
                         Map<String, Integer> cost) {
        super(name, localizedName, description);
        this.cost = cost;
    }

}
