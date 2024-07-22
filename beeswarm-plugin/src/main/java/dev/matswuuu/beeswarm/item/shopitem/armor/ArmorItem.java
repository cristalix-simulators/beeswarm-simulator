package dev.matswuuu.beeswarm.item.shopitem.armor;

import dev.matswuuu.beeswarm.item.PassiveAbility;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends AbstractShopItem implements PassiveAbility {

    Map<Stats, Double> buffs;
    long capacity;

    public ArmorItem(String name, String localizedName, String description,
                     String shop, long price, long capacity, String part,
                     Map<String, Integer> shopCost, Map<String, Double> buffs) {
        super(name, localizedName, description, shop, price, shopCost, buffs, part);
        this.buffs = getBuffs();
        this.capacity = capacity;
    }

}
