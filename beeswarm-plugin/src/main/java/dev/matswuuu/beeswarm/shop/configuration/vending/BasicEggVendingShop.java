package dev.matswuuu.beeswarm.shop.configuration.vending;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class BasicEggVendingShop extends Shop<ShopProduct> implements VendingShop {

    double[] size;

    @Override
    public double[] getSize() {
        return size;
    }

}
