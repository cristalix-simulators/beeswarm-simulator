package dev.matswuuu.beeswarm.shop.small.vending.hiveslot;

import dev.matswuuu.beeswarm.shop.single.AbstractSingleShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.inventory.ItemStack;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HiveSlotVendingShop extends AbstractSingleShop {

    long[] prices;

}
