package org.matswuuu.shop;

import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.item.shopitem.ShopItem;

import java.util.List;

public record Shop(String name,
                   String localizedName,
                   List<ShopItem> items) {
}
