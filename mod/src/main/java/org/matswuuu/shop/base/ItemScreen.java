package org.matswuuu.shop.base;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.shop.base.data.ShopItem;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemScreen extends GuiScreen {

    AbstractElement leftRectangle = new CarvedRectangle()
            .setColor(Palette.GREY_DARK.alpha(0.2))
            .setPos(new V3(-220, 0))
            .setSize(new V3(300, 400))
            .setOriginAndAlign(Relative.CENTER);
    AbstractElement rightRectangle = new CarvedRectangle()
            .setColor(Palette.GREY_DARK.alpha(0.2))
            .setPos(new V3(200, 0))
            .setSize(new V3(500, 400))
            .setOriginAndAlign(Relative.CENTER);

    public ItemScreen(String shop, ShopItem item) {
        val button = new Button(item.isPurchased() ? "beeswarm.shop.equip" : "beeswarm.shop.buy", ButtonColor.GREEN)
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
        button.onLeftClick(e -> {
            close();
            new AdvancedModTransfer()
                    .writeString(shop)
                    .writeInt(item.getIndex())
                    .send("bss:shop_buy");
        });

        val itemRender = new ItemRender(item.getItemStack(), true, true)
                .setPos(new V3(0, -40))
                .setSize(new V3(280, 280))
                .setOriginAndAlign(Relative.CENTER);
        leftRectangle.addChild(button, itemRender);

        val nameText = new Text(item.getLocalizedName())
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(30, 30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val descriptionText = new Text("§7" + item.getDescription())
                .setLineHeight(25)
                .setAutoSkip(400)
                .setPos(new V3(30, 70))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val itemLayout = new HorizontalLayout(10)
                .setPos(new V3(30, -30))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        for (val e : item.getCost().entrySet()) {
            val amountText = (Text) new Text(String.valueOf(e.getValue()))
                    .setScale(new V3(1.3, 1.3))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);

            val image = (Image) new Image("mcpatcher/cit/" + e.getKey() + ".png")
                    .setSize(new V3(65, 65))
                    .setOriginAndAlign(Relative.BOTTOM_LEFT)
                    .addChild(amountText);

            itemLayout.addChild(image);
        }

        rightRectangle.addChild(nameText, descriptionText, itemLayout);
        addChild(leftRectangle, rightRectangle);
    }

    @Override
    public void open() {
        super.open();

        Animation.play(leftRectangle, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            leftRectangle.getScale().set(scale);
            rightRectangle.setAlpha(progress).getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(leftRectangle, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            leftRectangle.getScale().set(scale);
            rightRectangle.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
