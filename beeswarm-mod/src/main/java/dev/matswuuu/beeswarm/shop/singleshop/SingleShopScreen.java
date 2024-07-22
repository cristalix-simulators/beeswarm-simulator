package dev.matswuuu.beeswarm.shop.singleshop;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import dev.matswuuu.sprukkit.utils.elements.ScrollSelector;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopScreen extends GuiScreen {

    CarvedRectangle bgRectangle = new CarvedRectangle()
            .setColor(Palette.GREY_DARK.alpha(0.2))
            .setSize(new V3(300, 400))
            .setOriginAndAlign(Relative.CENTER);
    Text honeyCostText = new Text()
            .setScale(new V3(1.3, 1.3))
            .setPos(new V3(0, -65))
            .setOriginAndAlign(Relative.BOTTOM);

    Map<String, Integer> itemCost;

    @NonFinal
    HorizontalLayout itemLayout;

    public SingleShopScreen(LoadedSingleShop shop) {
        this.itemCost = shop.getItemCost();

        val honeyCost = shop.getHoneyCost();
        if (honeyCost >= 0) {
            val button = new Button("beeswarm.shop.buy", ButtonColor.GREEN)
                    .setPos(new V3(0, 50))
                    .setOriginAndAlign(Relative.BOTTOM);

            if (shop.getAmounts().size() > 1) {
                val selector = new ScrollSelector<>(shop.getAmounts());
                selector.setSize(new V3(250, 30))
                        .setPos(new V3(0, -20))
                        .setOriginAndAlign(Relative.BOTTOM);
                selector.onScroll((e, value) -> {
                    if (honeyCost > 0) honeyCostText.setValue("§6" + Utils.formatNumber(honeyCost * value));
                    if (!itemCost.isEmpty()) createItemLayout(value);
                });
                selector.setSelected(0);

                bgRectangle.addChild(selector);

                button.onLeftClick(e -> {
                    close();
                    new AdvancedModTransfer()
                            .writeString(shop.getName())
                            .writeInt(selector.getSelected())
                            .send("bss:sshop_buy");
                });
            } else {
                button.onLeftClick(e -> {
                    close();
                    new AdvancedModTransfer()
                            .writeString(shop.getName())
                            .writeInt(1)
                            .send("bss:sshop_buy");
                });
            }

            if (honeyCost > 0) {
                honeyCostText.setValue("§6" + Utils.formatNumber(honeyCost));
                bgRectangle.addChild(honeyCostText);
            }

            createItemLayout(1);
            bgRectangle.addChild(button);
        } else {
            val purchasedText = new Text("beeswarm.singleshop.maxamount")
                    .setScale(new V3(1.3, 1.3))
                    .setPos(new V3(0, -55))
                    .setOriginAndAlign(Relative.BOTTOM);

            bgRectangle.addChild(purchasedText);
        }

        val itemRender = new ItemRender(shop.getItemStack(), true, true)
                .setPos(new V3(0, 25))
                .setSize(new V3(245, 245))
                .setOriginAndAlign(Relative.TOP);

        val nameText = new Text(shop.getLocalizedName())
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(0, -40))
                .setOriginAndAlign(Relative.TOP);

        bgRectangle.addChild(itemRender, nameText);
        addChild(bgRectangle);
    }

    private void createItemLayout(int amount) {
        bgRectangle.removeChild(itemLayout);

        itemLayout = new HorizontalLayout(10)
                .setPos(new V3(0, 110))
                .setOriginAndAlign(Relative.CENTER);

        for (val e : itemCost.entrySet()) {
            val amountText = (Text) new Text(String.valueOf(e.getValue() * amount))
                    .setScale(new V3(1.25, 1.25))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);

            val image = (Image) new Image(e.getKey())
                    .setSize(new V3(60, 60))
                    .addChild(amountText);

            itemLayout.addChild(image);
        }

        bgRectangle.addChild(itemLayout);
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
