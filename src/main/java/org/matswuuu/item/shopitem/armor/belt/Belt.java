package org.matswuuu.item.shopitem.armor.belt;

import lombok.Getter;
import org.bukkit.Location;
import org.matswuuu.item.shopitem.armor.ArmorItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.User;

import java.util.HashMap;

@Getter
public class Belt extends ArmorItem {
    public Belt(String name, String localizedName, String description, String wordDescription,
               Shop shop, long price, Location location, long capacity) {
        super(name, localizedName, description, wordDescription, shop, price, location,
                capacity, User.Equipment.BELT);
    }
}
