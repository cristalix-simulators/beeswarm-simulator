package org.matswuuu.item.shopitem.armor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.User;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class ArmorItem extends ShopItem {
    long capacity;
    User.Equipment part;

    public ArmorItem(String name, String localizedName, String description, String wordDescription,
                     Shop shop, long price, Location location, long capacity, User.Equipment part) {
        super(name, localizedName, description, wordDescription, shop, price, location);
        this.capacity = capacity;
        this.part = part;
    }
}
