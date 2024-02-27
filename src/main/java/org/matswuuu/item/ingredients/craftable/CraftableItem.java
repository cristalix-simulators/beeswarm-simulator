package org.matswuuu.item.ingredients.craftable;

import lombok.Getter;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Treat;

import java.util.HashMap;

@Getter
public enum CraftableItem implements Craftable {
    MOON_CHARM("Полумесяц",
            new HashMap<Item, Integer>(){{
              put(Treat.PINEAPPLE, 20);
              put(Treat.BLUEBERRY, 20);
              put(Treat.STRAWBERRY, 20);
            }}
    ),
    ;

    private final String name;
    private final HashMap<Item, Integer> craftCost;

    CraftableItem(String name, HashMap<Item, Integer> craftCost) {
        this.name = name;
        this.craftCost = craftCost;

        Craftable.items.add(this);
        Item.items.add(this);
    }
}

