package org.matswuuu.item.craftable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.AbstractItem;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CraftableItem extends AbstractItem implements InventoryItem {

    Map<String, Integer> cost;

    public CraftableItem(String name, String localizedName, String description, Map<String, Integer> cost) {
        super(name, localizedName, description);
        this.cost = cost;
    }

}
