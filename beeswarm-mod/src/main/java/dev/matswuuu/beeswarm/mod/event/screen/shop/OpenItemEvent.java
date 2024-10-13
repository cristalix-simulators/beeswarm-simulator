package dev.matswuuu.beeswarm.mod.event.screen.shop;

import dev.matswuuu.beeswarm.mod.screen.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenItemEvent<T extends AbstractShop> extends AbstractShopEvent<T> {

    String itemName;

    public OpenItemEvent(T shop, String itemName) {
        super(shop);
        this.itemName = itemName;
    }

}
