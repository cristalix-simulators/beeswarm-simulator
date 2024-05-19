package org.matswuuu.shop.single.basicegg;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.shop.single.AbstractSingleShop;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BasicEggSingleShop extends AbstractSingleShop {

    long[] prices;
    AbstractItem item;

    public BasicEggSingleShop(String name, String localizedName, Location location, ItemStack itemStack,
                              long[] prices, AbstractItem item) {
        super(name, localizedName, location, itemStack, 0);
        this.prices = prices;
        this.item = item;
    }

}
