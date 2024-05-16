package org.matswuuu.shop.base;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.shop.AbstractShop;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BaseShop extends AbstractShop {

    List<ShopItem> items = new ArrayList<>();

    public BaseShop(String name, String localizedName, int beesRequired) {
        super(name, localizedName, beesRequired);
    }

}
