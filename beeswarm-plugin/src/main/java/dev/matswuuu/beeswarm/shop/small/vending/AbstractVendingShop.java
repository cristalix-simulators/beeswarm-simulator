package dev.matswuuu.beeswarm.shop.small.vending;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.shop.small.AbstractSmallShop;
import dev.matswuuu.beeswarm.shop.small.SmallShopItemData;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public abstract class AbstractVendingShop<T extends SmallShopItemData> extends AbstractSmallShop<T> {


}
