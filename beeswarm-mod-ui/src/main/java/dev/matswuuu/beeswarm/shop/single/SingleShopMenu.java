package dev.matswuuu.beeswarm.shop.single;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.shop.ShopMenu;
import gg.cristalix.enginex.element.Container;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopMenu extends ShopMenu<Container> {

    SingleProductElement element;

    public SingleShopMenu(SingleProductElement element) {
        super(new Container());
        this.element = element;
        getRootElement()
                .addChild(element);
    }

    @SuppressWarnings("unchecked")
    public <T extends SingleProductElement> T getElement() {
        return (T) element;
    }

}
