package org.matswuuu.item.shopitem.armor.bag;


import lombok.Getter;
import org.bukkit.Location;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.shopitem.armor.ArmorItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.*;

@Getter
public class Bag extends ArmorItem {

    public Bag(String name, String localizedName, String description, String wordDescription,
               Shop shop, long price, Location location, long capacity) {
        super(name, localizedName, description, wordDescription, shop, price, location,
                capacity, User.Equipment.CHESTPLATE);
    }
}
