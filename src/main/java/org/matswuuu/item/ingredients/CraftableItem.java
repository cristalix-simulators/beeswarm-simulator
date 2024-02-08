package org.matswuuu.item.ingredients;

import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.matswuuu.item.Item;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

@Getter
public enum CraftableItem implements Item {
    MOON_CHARM("Полумесяц",
            new HashMap<Item, Integer>(){{
              put(Treat.PINEAPPLE, 20);
              put(Treat.BLUEBERRY, 20);
              put(Treat.STRAWBERRY, 20);
            }}
    ),
    STAR_JELLY("Звёздное желе",
            new HashMap<Item, Integer>(){{
                put(MOON_CHARM, 75);
            }}
    ),
    GLITTER("Волшебная пыль",
            new HashMap<Item, Integer>(){{
                put(MOON_CHARM, 25);
            }}
    );

    private final String name;
    private final HashMap<Item, Integer> cost;

    CraftableItem(String name, HashMap<Item, Integer> cost) {
        this.name = name;
        this.cost = cost;
    }
}

