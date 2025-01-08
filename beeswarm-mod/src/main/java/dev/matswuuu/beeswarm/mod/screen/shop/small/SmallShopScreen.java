package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.mod.screen.shop.ShopScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopScreen extends ShopScreen {

    SmallShopItemElement item;

    public SmallShopScreen(SmallShop shop) {
        this.item = shop.getItem();

        mainElement = new Image("small_shop")
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(item);

        addChild(mainElement);
    }

    public void open(long total) {
        item.setTotal(total);
        super.open();
    }

}
