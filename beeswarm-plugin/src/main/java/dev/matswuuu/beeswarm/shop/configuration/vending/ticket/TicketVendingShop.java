package dev.matswuuu.beeswarm.shop.configuration.vending.ticket;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.shop.configuration.vending.VendingShop;
import dev.matswuuu.beeswarm.shop.configuration.product.Product;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TicketVendingShop extends Shop<Product> implements VendingShop {

    double[] size;
    float yaw;

    long a1 = 500_000;
    long d = 500_000;

    @Override
    public double[] getSize() {
        return size;
    }

    @Override
    public float getYaw() {
        return yaw;
    }

}
