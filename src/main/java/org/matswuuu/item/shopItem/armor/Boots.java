package org.matswuuu.item.shopItem.armor;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.utils.Utils;

import java.util.HashMap;

@Getter
public enum Boots implements Armor {
    BASIC_BOOTS("Обычные ботинки", "Собирает пыльцу, когда Вы идете по цветам",
            Shop.NOOB_SHOP, 4_400, 0,
            new HashMap<Stats, Double>(){{
                put(Stats.MOVE_SPEED, 0.05);
                put(Stats.CONVERT_RATE, 0.05);
            }},
            new HashMap<Item, Integer>(){{
                put(Treat.SUNFLOWER_SEED, 3);
                put(Treat.BLUEBERRY, 3);
            }}, -20, 101, 19, 180
    )
    ;

    private final String name;
    private final String description;
    private final Shop shop;
    private final long price;
    private final long capacity;
    private final HashMap<Item, Integer> cost;
    private final HashMap<Stats, Double> stats;
    private final Location location; // локация для показа предмета

    private final User.Equipment part = User.Equipment.BOOTS;

    Boots(String name, String description, Shop shop, long price, long capacity, HashMap<Stats, Double> stats,
          HashMap<Item, Integer> cost, int x, int y, int z, int yaw) {
        this.name = name;
        this.description = description;
        this.shop = shop;
        this.price = price;
        this.capacity = capacity;
        this.stats = stats;
        this.cost = cost;

        location = new Location(shop.getWorlds().getWorld(), x - 0.5, y, z - 0.5, yaw, 0);

        shop.getItems().add(this);
    }
}
