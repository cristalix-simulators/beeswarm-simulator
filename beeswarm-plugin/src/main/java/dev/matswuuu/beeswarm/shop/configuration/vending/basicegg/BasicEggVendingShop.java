package dev.matswuuu.beeswarm.shop.configuration.vending.basicegg;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShop;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
public class BasicEggVendingShop extends Shop<Product> implements VendingShop {

    double[] size;
    float yaw;

    @Override
    public double[] getSize() {
        return size;
    }

    @Override
    public float getYaw() {
        return yaw;
    }

}
