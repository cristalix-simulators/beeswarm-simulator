package org.matswuuu.item.shopitem.armor;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.PassiveAbility;
import org.matswuuu.user.Equipment;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.Stats;

import java.util.Map;


@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class ArmorItem extends AbstractShopItem implements PassiveAbility {

    String name;
    String localizedName;
    ItemStack texture;
    Map<Stats, Double> buffs;

    long capacity;

    public ArmorItem(String name, String localizedName, String description,
                     String shop, long price, long capacity, Equipment part,
                     Map<String, Integer> shopCost, Map<Stats, Double> buffs) {
        super(name, localizedName, description, shop, price, shopCost, buffs, part);
        this.name = name;
        this.localizedName = localizedName;
        this.texture = itemStack;
        this.buffs = buffs;
        this.capacity = capacity;
    }

}
