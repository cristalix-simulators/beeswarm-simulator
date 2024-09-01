package dev.matswuuu.beeswarm.shop.small;

import dev.matswuuu.beeswarm.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public abstract class AbstractSmallShop<T extends SmallShopItemData> extends AbstractShop {

    T itemData;

}
