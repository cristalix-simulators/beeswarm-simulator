package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.shop.configuration.Shop;

public interface ShopManager<T extends Shop> {

    void setupShop(T shop);

}
