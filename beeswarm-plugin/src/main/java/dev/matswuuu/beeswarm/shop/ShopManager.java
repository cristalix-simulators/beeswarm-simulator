package dev.matswuuu.beeswarm.shop;

public interface ShopManager<T extends AbstractShop> {

    void setupShop(T shop);

}
