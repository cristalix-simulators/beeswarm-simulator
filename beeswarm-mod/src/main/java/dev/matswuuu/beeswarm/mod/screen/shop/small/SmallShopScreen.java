package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.mod.screen.shop.ShopScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopScreen extends ShopScreen<SingleItemElement> {

    public SmallShopScreen(SmallShop shop) {
        rootElement = shop.getItem();
        addChild(rootElement);
    }

    public void open(long total) {
        rootElement.setTotal(total);
        super.open();
    }

}
