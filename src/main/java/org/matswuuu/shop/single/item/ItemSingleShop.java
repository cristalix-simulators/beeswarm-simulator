package org.matswuuu.shop.single.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.shop.single.AbstractSingleShop;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemSingleShop extends AbstractSingleShop {

    AbstractItem item;
    int[] amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    int limit;

    public ItemSingleShop(String name, String localizedName, Location location, ItemStack itemStack,
                          int beesRequired, AbstractItem item, int[] amounts, long honeyCost,
                          Map<String, Integer> itemCost, int limit) {
        super(name, localizedName, location, itemStack, beesRequired);
        this.item = item;
        this.amounts = amounts;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.limit = limit;
    }

}
