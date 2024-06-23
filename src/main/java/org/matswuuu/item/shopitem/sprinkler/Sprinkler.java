package org.matswuuu.item.shopitem.sprinkler;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.user.Equipment;
import org.matswuuu.user.badge.BadgeType;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.Stats;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Sprinkler extends AbstractShopItem {

    int count;
    int radius;
    int power;
    int rate;
    BadgeType badge;

    public Sprinkler(String name, String localizedName, String description, long price,
                     int count, int radius, int power, int rate, String badge) {
        super(name, localizedName, description, "sprinklershop", price, Map.of(), Map.of(), "SPRINKLER");
        this.count = count;
        this.radius = radius;
        this.power = power;
        this.rate = rate;
        this.badge = BadgeType.valueOf(badge);
    }

}
