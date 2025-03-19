package dev.matswuuu.beeswarm.shop.configurer;

import dev.matswuuu.beeswarm.shop.configuration.Shop;

public interface ShopConfigurer<T extends Shop<?>> {

    boolean supports(Shop<?> shop);

    void configure(T shop);

}
