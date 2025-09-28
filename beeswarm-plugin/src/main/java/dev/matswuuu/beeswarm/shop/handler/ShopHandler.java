package dev.matswuuu.beeswarm.shop.handler;

import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.configuration.Shop;
import dev.matswuuu.beeswarm.user.data.User;
import org.springframework.core.Ordered;

public interface ShopHandler<T extends Shop<?>> extends Ordered {

    @Override
    default int getOrder() {
        return 0;
    }

    boolean supports(Shop<?> shop);

    default ShopProduct getProduct(User gamePlayer, T shop, String productId) {
        return shop.getProduct(productId);
    }

    void open(User gamePlayer, T shop);

    void buy(User gamePlayer, T shop, ShopProduct product, long amount);

}
