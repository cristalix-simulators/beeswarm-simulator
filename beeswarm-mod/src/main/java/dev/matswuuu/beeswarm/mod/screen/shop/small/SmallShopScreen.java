package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.mod.screen.shop.ShopScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import dev.matswuuu.beeswarm.mod.utils.ScreenUtil;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopScreen extends ShopScreen {

    SingleItemElement item;

    public SmallShopScreen(SmallShop shop) {
        this.item = shop.getItem();
        rootElement = item;
        addChild(item);
    }

    public void open(long total) {
        item.setTotal(total);
        super.open();
    }

}
