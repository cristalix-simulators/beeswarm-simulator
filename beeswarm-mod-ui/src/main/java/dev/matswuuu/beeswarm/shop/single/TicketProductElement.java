package dev.matswuuu.beeswarm.shop.single;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.data.shop.TicketShop;
import gg.cristalix.enginex.Enginex;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Collections;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PROTECTED)
public class TicketProductElement extends SingleProductElement {

    long start;
    long step;
    long count;

    public TicketProductElement(String shopName, ShopProduct product) {
        super(shopName, product);
    }

    @Override
    public long getHoneyPrice() {
        amountInput.setMaxLength(6);
        return TicketShop.getHoneyPrice(start, step, count, amountSelected);
    }

    public void update(long start, long step, long count, double playerHoney) {
        this.start = start;
        this.step = step;
        this.count = count;
        update(product, Collections.emptyMap(), playerHoney, false);
    }

}
