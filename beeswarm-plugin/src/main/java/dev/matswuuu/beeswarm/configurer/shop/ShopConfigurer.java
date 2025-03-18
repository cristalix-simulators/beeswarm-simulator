package dev.matswuuu.beeswarm.configurer.shop;

import dev.matswuuu.beeswarm.shop.AbstractShop;

public interface ShopConfigurer<T extends AbstractShop> {

    boolean supports(AbstractShop shop);

    void configure(T shop);

}
