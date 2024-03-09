package org.matswuuu.item.shopitem.armor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends ShopItem {
    long capacity;
    User.Equipment part;

    public ArmorItem(String name, String localizedName, String description, String wordDescription,
                     String shop, long price, int[] loc, long capacity, User.Equipment part,
                     Map<String, Integer> shopCost, Map<Stats, Double> stats) {
        super(name, localizedName, description, wordDescription, shop, price, loc, shopCost, stats);
        this.capacity = capacity;
        this.part = part;
    }
}
