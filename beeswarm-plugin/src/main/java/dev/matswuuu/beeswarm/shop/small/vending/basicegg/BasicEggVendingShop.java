package dev.matswuuu.beeswarm.shop.small.vending.basicegg;

import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import dev.matswuuu.beeswarm.shop.small.vending.AbstractVendingShop;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class BasicEggVendingShop extends AbstractVendingShop<SmallShopItemData> {

}
