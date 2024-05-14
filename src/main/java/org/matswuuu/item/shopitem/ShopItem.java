package org.matswuuu.item.shopitem;

import org.bukkit.inventory.ItemStack;

public interface ShopItem {

    String shop = null;
    ItemStack itemStack = null;
    long price = 0;

    default String getShop() {
        return shop;
    }

    default ItemStack getItemStack() {
        return itemStack;
    }

    default long getPrice() {
        return price;
    }

}
