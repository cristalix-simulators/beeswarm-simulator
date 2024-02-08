package org.matswuuu.item.shopItem.armor;


import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.Shop;
import org.matswuuu.item.Item;
import org.matswuuu.item.shopItem.tool.Tool;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.ItemBuilder;
import org.matswuuu.utils.Utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;

@Getter
public enum Bag implements Armor {
    POUCH("Мешок", Shop.NOOB_SHOP, 0, 200),
    JAR("Банка", Shop.NOOB_SHOP, 650, 750),
    BACKPACK("Рюкзак", Shop.NOOB_SHOP, 5_500, 3_500);

    private final String name;
    private final Shop shop;
    private final long price;
    private final long capacity;
    private final ItemStack itemStack;
    private final String[] description;

    private final User.Equipment part = User.Equipment.CHESTPLATE;

    private HashMap<Item, Integer> cost = new HashMap<>();
    private HashMap<Stats, Double> stats = new HashMap<>();


    Bag(String name, Shop shop, long price, long capacity) {
        this.name = name;
        this.shop = shop;
        this.price = price;
        this.capacity = capacity;

        description = new String[]{
                "§7Вместимость: §c" + Utils.toBeautiful(capacity),
        };

        HashMap<String, String> stringTags = new HashMap<String, String>(){{
            put("beeswarm", name().toLowerCase());
        }};

        itemStack = ItemBuilder.builder()
                .material(Material.GOLD_CHESTPLATE)
                .name("§6§l" + name)
                .localizedName(name())
                .lore(description)
                .unbreakable(true)
                .stringTags(stringTags)
                .build()
                .toItemStack();

        shop.getItems().add(this);
    }

    Bag(String name, Shop shop, long price, long capacity, HashMap<Stats, Double> stats) {
        this(name, shop, price, capacity);
        this.stats = stats;
    }

    Bag(String name, Shop shop, long price, long capacity,
        HashMap<Stats, Double> stats, HashMap<Item, Integer> cost) {
        this(name, shop, price, capacity, stats);
        this.cost = cost;
    }
}
