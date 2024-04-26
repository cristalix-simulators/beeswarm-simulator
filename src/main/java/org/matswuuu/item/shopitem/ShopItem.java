package org.matswuuu.item.shopitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class ShopItem extends AbstractItem {

    String shop;
    long price;
    Map<String, Integer> shopCost;
    Map<Stats, Double> stats;
    User.Equipment part;

    public ShopItem(String name, String localizedName, String description, String wordDescription,
                    String shop, long price, Map<String, Integer> shopCost, Map<Stats, Double> stats, User.Equipment part) {
        super(name, localizedName, description, wordDescription);
        this.shop = shop;
        this.price = price;
        this.shopCost = shopCost;
        this.stats = stats;
        this.part = part;
    }

}
