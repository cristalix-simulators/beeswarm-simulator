package org.matswuuu.item.shopItem.armor;

import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.item.ingredients.CraftableItem;
import org.matswuuu.item.ingredients.Treat;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.utils.Utils;

import java.net.CacheRequest;
import java.util.HashMap;

@Getter
public enum Hat implements Armor {
    HELMET("Шлем", "Каска, дающая дополнительную пыльцу и помогающая предотвратить травмы головы",
            Shop.NOOB_SHOP, 30_000, 0,
            new HashMap<Stats, Double>(){{
                put(Stats.POLLEN, 0.1);
                put(Stats.DEFENSE, 0.25);
            }},
            new HashMap<Item, Integer>(){{
                put(Treat.PINEAPPLE, 5);
                put(CraftableItem.MOON_CHARM, 1);
            }}, -22, 101, 19, 180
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

    private final User.Equipment part = User.Equipment.HELMET;

    Hat(String name, String description, Shop shop, long price, long capacity, HashMap<Stats, Double> stats,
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
