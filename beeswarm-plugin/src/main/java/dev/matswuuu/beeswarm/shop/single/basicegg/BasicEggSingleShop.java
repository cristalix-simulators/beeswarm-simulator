package dev.matswuuu.beeswarm.shop.single.basicegg;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BasicEggSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    long[] prices;
    AbstractItem item;

    public BasicEggSingleShop(String name, String localizedName, Location location, ItemStack itemStack,
                              long[] prices, AbstractItem item) {
        super(name, localizedName, location, 0);
        this.itemStack = itemStack;
        this.prices = prices;
        this.item = item;
    }

}
