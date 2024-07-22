package dev.matswuuu.beeswarm.shop.single.hiveslot;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    long[] prices;

    public HiveSlotSingleShop(String name, String localizedName, Location location, ItemStack itemStack, long[] prices) {
        super(name, localizedName, location, 25);
        this.itemStack = itemStack;
        this.prices = prices;
    }

}
