package dev.matswuuu.beeswarm.configuration.shop.amulet;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import lombok.experimental.SuperBuilder;

@SuperBuilder
public class AmuletShop extends AbstractShop {

    @Override
    public AbstractShopItemData getItem(String itemName) {
        return null;
    }

}
