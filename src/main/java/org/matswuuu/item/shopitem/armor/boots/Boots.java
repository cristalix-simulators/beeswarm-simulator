package org.matswuuu.item.shopitem.armor.boots;

import lombok.Getter;
import lombok.val;
import org.bukkit.Location;
import org.matswuuu.item.shopitem.armor.ArmorItem;
import org.matswuuu.item.shopitem.shop.Shop;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.HashMap;
import java.util.function.Consumer;

@Getter
public class Boots extends ArmorItem {
    public Boots(String name, String localizedName, String description, String wordDescription,
                 Shop shop, long price, Location location, long capacity) {
        super(name, localizedName, description, wordDescription, shop, price, location,
                capacity, User.Equipment.BOOTS);
    }
}
