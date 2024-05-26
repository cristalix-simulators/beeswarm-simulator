package org.matswuuu.shop.base;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.shop.AbstractShop;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BaseShop extends AbstractShop {

    List<BaseShopItemData> items = new ArrayList<>();
    boolean multiple;

    public BaseShop(String name, String localizedName, int beesRequired, boolean multiple) {
        super(name, localizedName, beesRequired);
        this.multiple = multiple;
    }

}
