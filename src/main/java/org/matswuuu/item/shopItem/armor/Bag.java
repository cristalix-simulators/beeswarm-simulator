package org.matswuuu.item.shopItem.armor;


import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.utils.Utils;

import java.util.*;

@Getter
public enum Bag implements Armor {
    POUCH("Мешочек", "Маленький мешочек",
            Shop.NOOB_SHOP, 0, 200, -22, 101, 22, 180),
    JAR("Банка", "Прочная пластиковая банка. Вмещает в два раза больше, чем мешочек",
            Shop.NOOB_SHOP, 650, 750, -20, 101, 22, 180),
    BACKPACK("Рюкзак", "Тяжелый рюкзак",
            Shop.NOOB_SHOP, 5_500, 3_500, -18, 101, 22, 180),
    CANISTER("Канистра", "Высокотехнологичный контейнер, повышающий скорость конвертации",
            Shop.NOOB_SHOP, 22_000, 10_000,
            new HashMap<Stats, Double>(){{
                put(Stats.CONVERT_RATE, 0.3);
            }}, -16, 101, 22, 180
    ),
    ;

    private final String name;
    private final String description;
    private final Shop shop;
    private final long price;
    private final long capacity;
    private final Location location; // локация для показа предмета

    private final User.Equipment part = User.Equipment.CHESTPLATE;

    private HashMap<Item, Integer> cost = new HashMap<>();
    private HashMap<Stats, Double> stats = new HashMap<>();


    Bag(String name, String description, Shop shop, long price, long capacity, int x, int y, int z, int yaw) {
        this.name = name;
        this.description = description;
        this.shop = shop;
        this.price = price;
        this.capacity = capacity;

        location = new Location(shop.getWorlds().getWorld(), x - 0.5, y, z - 0.5, yaw, 0);

        shop.getItems().add(this);
    }

    Bag(String name, String description, Shop shop, long price, long capacity,
        HashMap<Stats, Double> stats, int x, int y, int z, int yaw) {
        this(name, description, shop, price, capacity, x, y, z, yaw);
        this.stats = stats;
    }

    Bag(String name, String description,  Shop shop, long price, long capacity,
        HashMap<Stats, Double> stats, HashMap<Item, Integer> cost,
        int x, int y, int z, int yaw) {
        this(name, description, shop, price, capacity, stats, x, y, z, yaw);
        this.cost = cost;
    }
}
