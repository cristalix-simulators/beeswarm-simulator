package org.matswuuu.shop.singleshop;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.shop.base.data.Shop;
import org.matswuuu.shop.base.data.ShopItem;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.elements.ScrollSelector;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopScreen extends GuiScreen {

    AbstractElement bgRectangle = new CarvedRectangle()
            .setColor(Palette.GREY_DARK.alpha(0.2))
            .setSize(new V3(300, 400))
            .setOriginAndAlign(Relative.CENTER);

    public SingleShopScreen(SingleShop shop) {
        ScrollSelector<Integer> selector = new ScrollSelector<>(shop.getAmounts());
        selector.setSize(new V3(200, 30))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);

        val button = new Button("beeswarm.shop.buy", ButtonColor.GREEN)
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
        button.onLeftClick(e -> {
            close();
            new AdvancedModTransfer()
                    .writeString(shop.getName())
                    .writeInt(selector.getSelected())
                    .send("bss:single_shop_buy");
        });

        val itemRender = new ItemRender(shop.getItemStack(), true, true)
                .setPos(new V3(0, -40))
                .setSize(new V3(280, 280))
                .setOriginAndAlign(Relative.CENTER);

        val nameText = new Text(shop.getLocalizedName())
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(30, 30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val itemLayout = new HorizontalLayout(10)
                .setPos(new V3(30, -30))
                .setOriginAndAlign(Relative.CENTER);

        for (val e : shop.getItemCost().entrySet()) {
            val amountText = (Text) new Text(String.valueOf(e.getValue()))
                    .setScale(new V3(1.3, 1.3))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);

            val image = (Image) new Image("mcpatcher/cit/" + e.getKey() + ".png")
                    .setSize(new V3(65, 65))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT)
                    .addChild(amountText);

            itemLayout.addChild(image);
        }

        bgRectangle.addChild(selector, button, itemRender, nameText, itemLayout);
        addChild(bgRectangle);
    }

    @Override
    public void open() {
        super.open();

        Animation.play(bgRectangle, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            bgRectangle.getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            val scale = 1 - 0.3 * progress;

            bgRectangle.getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
