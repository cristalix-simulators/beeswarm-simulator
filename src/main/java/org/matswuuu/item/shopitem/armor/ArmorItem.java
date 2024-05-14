package org.matswuuu.item.shopitem.armor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.user.Equipment;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.Stats;

import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends AbstractShopItem {

    long capacity;

    public ArmorItem(String name, String localizedName, String description,
                     String shop, long price, long capacity, Equipment part,
                     Map<String, Integer> shopCost, Map<Stats, Double> stats) {
        super(name, localizedName, description, shop, price, shopCost, stats, part);
        this.capacity = capacity;
    }

}
