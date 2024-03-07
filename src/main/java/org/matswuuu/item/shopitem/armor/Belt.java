package org.matswuuu.item.shopitem.armor;

import lombok.Getter;
import org.bukkit.Location;
import org.matswuuu.item.shopItem.Shop;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;

@Getter
public enum Belt implements Armor {
    BELT_POCKET("Ремень с карманом", "Крепится к талии, чтобы увеличить размер контейнера",
            Shop.NOOB_SHOP, 14_000, 5_000,
            new HashMap<Stats, Double>(){{
                put(Stats.LOOT_LUCK, 0.25);
                put(Stats.CONVERT_RATE, 0.05);
            }},
            new HashMap<AbstractItem, Integer>(){{
                put(Treat.SUNFLOWER_SEED, 10);
            }}, -18, 101, 19, 180
    )
    ;

    private final String name;
    private final String description;
    private final Shop shop;
    private final long price;
    private final long capacity;
    private final HashMap<AbstractItem, Integer> cost;
    private final HashMap<Stats, Double> stats;
    private final Location location; // локация для показа предмета

    private final User.Equipment part = User.Equipment.BELT;

    Belt(String name, String description, Shop shop, long price, long capacity, HashMap<Stats, Double> stats,
         HashMap<AbstractItem, Integer> cost, int x, int y, int z, int yaw) {
        this.name = name;
        this.description = description;
        this.shop = shop;
        this.price = price;
        this.capacity = capacity;
        this.stats = stats;
        this.cost = cost;

        location = new Location(shop.getWorlds().getWorld(), x - 0.5, y, z - 0.5, yaw, 0);

        shop.getItems().add(this);
        items.add(this);
    }
}
