package org.matswuuu.shop.single;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.shop.AbstractShop;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractSingleShop extends AbstractShop {

    Location location;
    ItemStack itemStack;

    public AbstractSingleShop(String name, String localizedName, Location location,
                              ItemStack itemStack, int beesRequired) {
        super(name, localizedName, beesRequired);
        this.location = location;
        this.itemStack = itemStack;
    }

}
