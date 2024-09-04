package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.utils.ScreenUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallShopScreen extends GuiScreen {

    SmallShopItemElement item;

    public SmallShopScreen(SmallShop shop) {
        this.item = shop.getItem();

        val glow = new Image("textures/others/glow.png")
                .setColor(Palette.GREY_MIDDLE.alpha(0.28))
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER);

        val shopImage = new Image("small_shop")
                .setSize(new V3(960, 830))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(item, glow);

        val vignette = new Image("textures/misc/vignette.png")
                .setColor(Palette.YELLOW_MIDDLE.alpha(0.28))
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER);
        val backgroundCarved = new CarvedRectangle()
                .setColor(Palette.BLACK.alpha(0.28))
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(vignette);
        val backgroundImage = new Image("background")
                .setColor(Palette.GREY_DARK)
                .setSize(ScreenUtil.getScreenSize())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(backgroundCarved);

        addChild(backgroundImage, shopImage);
    }

    public void open(double honey) {
        val honeyPrice = item.getHoneyPrice();

        val amountSwitcher = item.getElementById("amount-switcher", Switcher.class);
        val amounts = item.getAmounts();
        for (int i = 0; i < amounts.size(); i++)
            amountSwitcher.getElement(i).setActive(amounts.get(i) * honeyPrice <= honey);
        item.setTotal((long) honey / honeyPrice);

        super.open();
        if (!Animation.hasAnimation(this, "open-close")) {
            Animation.play(this, "open-close", 0.2, (element, progress) ->
                    setAlpha(progress)
            );
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(this, "open-close")) {
            Animation.play(this, "open-close", 0.2, (element, progress) ->
                    setAlpha(1 - progress)
            ).onComplete(element -> super.close());
        }
    }

}
