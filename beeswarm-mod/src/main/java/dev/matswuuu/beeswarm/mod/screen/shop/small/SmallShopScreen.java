package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.mod.element.screen.AnimatedGuiScreen;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopScreen;
import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import dev.matswuuu.beeswarm.mod.utils.ScreenUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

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
