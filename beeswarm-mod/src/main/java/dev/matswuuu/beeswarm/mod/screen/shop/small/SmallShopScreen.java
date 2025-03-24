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
