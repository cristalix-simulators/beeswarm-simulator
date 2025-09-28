package dev.matswuuu.beeswarm.shop.configuration.vending;

import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.data.shop.TicketShop;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class TicketVendingShop extends Shop<ShopProduct> implements TicketShop, VendingShop {

    long start;
    long step;

    double[] size;

    @Override
    public long getStart() {
        return start;
    }

    @Override
    public long getStep() {
        return step;
    }

    @Override
    public double[] getSize() {
        return size;
    }

}
