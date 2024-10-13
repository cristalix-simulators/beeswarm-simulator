package dev.matswuuu.beeswarm.shop.small;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import dev.matswuuu.beeswarm.shop.AbstractShopItemData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractSmallShop<T extends SmallShopItemData> extends AbstractShop {

    T itemData;

    public AbstractShopItemData getItem() {
        return itemData;
    }

    @Override
    public AbstractShopItemData getItem(String itemName) {
        return itemData.getItemName().equals(itemName) ? itemData : null;
    }

}
