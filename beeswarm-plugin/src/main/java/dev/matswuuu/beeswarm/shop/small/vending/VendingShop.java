package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class VendingShop<T extends SmallShopItemData> extends AbstractSmallShop<T> {

}
