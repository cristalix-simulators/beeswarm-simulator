package dev.matswuuu.beeswarm.shop.single.amulet.star;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StarAmuletSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    String amulet;
    long honeyCost;
    int giftedRequired;

    public StarAmuletSingleShop(String name, String localizedName, Location location, ItemStack itemStack,
                                int beesRequired, String amulet, long honeyCost, int giftedRequired) {
        super(name, localizedName, location, beesRequired);
        this.itemStack = itemStack;
        this.amulet = amulet;
        this.honeyCost = honeyCost;
        this.giftedRequired = giftedRequired;
    }

}
