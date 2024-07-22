package dev.matswuuu.beeswarm.shop.base;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BaseShop extends AbstractShop {

    List<BaseShopItemData> items = new ArrayList<>();

    public BaseShop(String name, String localizedName, int beesRequired) {
        super(name, localizedName, beesRequired);
    }

}
