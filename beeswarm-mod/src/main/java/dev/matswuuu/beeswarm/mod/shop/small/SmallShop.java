package dev.matswuuu.beeswarm.mod.shop.small;

import dev.matswuuu.beeswarm.mod.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.shop.AbstractShop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShop extends AbstractShop {

    SingleItemElement item;
    SmallShopScreen screen;

    public SmallShop(String name, SingleItemElement item) {
        super(name);
        this.item = item;
        this.screen = new SmallShopScreen(this);
    }

    @Override
    public AbstractItemElement getItem(String itemName) {
        return item.getName().equals(itemName) ? item : null;
    }

}
