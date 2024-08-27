package dev.matswuuu.beeswarm.shop.single.basicegg;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BasicEggSingleShop extends AbstractSingleShop {

    ItemStack itemStack;
    long[] prices;
    AbstractItem item;


}
