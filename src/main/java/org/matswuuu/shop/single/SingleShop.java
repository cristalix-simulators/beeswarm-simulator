package org.matswuuu.shop.single;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.shop.AbstractShop;
import org.matswuuu.structures.Structure;
import org.matswuuu.utils.Utils;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SingleShop extends AbstractShop {

    Location location;
    AbstractItem item;
    ItemStack itemStack;
    int[] amounts;
    long honeyCost;
    Map<String, Integer> itemCost;

    public SingleShop(String name, String localizedName, Location location, AbstractItem item,
                      int[] amounts, long honeyCost, Map<String, Integer> itemCost) {
        super(name, localizedName);
        this.location = location;
        this.item = item;
        this.itemStack = Utils.getTexturedItemStack(name);
        this.amounts = amounts;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
    }

}
