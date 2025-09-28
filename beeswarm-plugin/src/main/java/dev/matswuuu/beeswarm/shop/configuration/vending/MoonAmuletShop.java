package dev.matswuuu.beeswarm.shop.configuration.vending;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.configuration.AmuletShop;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MoonAmuletShop extends Shop<ShopProduct> implements AmuletShop, VendingShop {

    double[] size;

    @Override
    public double[] getSize() {
        return size;
    }

}
