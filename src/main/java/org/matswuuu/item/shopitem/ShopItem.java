package org.matswuuu.item.shopitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.Stats;

import java.util.HashMap;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class ShopItem extends AbstractItem {
    Shop shop;
    long price;
    Location location;

    HashMap<AbstractItem, Integer> shopCost = new HashMap<>();
    HashMap<Stats, Double> stats = new HashMap<>();

    public ShopItem(String name, String localizedName, String description, String wordDescription,
                    Shop shop, long price, Location location) {
        super(name, localizedName, description, wordDescription);
        this.shop = shop;
        this.price = price;
        this.location = location;
    }
}
