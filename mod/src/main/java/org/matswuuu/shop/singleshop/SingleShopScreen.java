package org.matswuuu.shop.singleshop;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.Map;
import java.util.UUID;

public class SingleShopScreen extends GuiScreen {

    public SingleShopScreen(String shopName, String title, String description, String imageUrl,
                            String honeyCost, Map<String, Integer> itemCost) {
        val titleText = new Text(title)
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP);

        val descriptionText = new Text(description)
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(10, 10))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        val priceText = new Text(honeyCost)
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(-150, 70))
                .setOriginAndAlign(Relative.RIGHT);

        val image = (Image) new Image(imageUrl)
                .setSize(new V3(150, 150))
                .setPos(new V3(20, 0))
                .setOriginAndAlign(Relative.LEFT);

        val buyButton = new Button("Купить", ButtonColor.GREEN)
                .setPos(new V3(0, 50))
                .setOriginAndAlign(Relative.BOTTOM);
        buyButton.onLeftClick(e -> {
            close();
            new ModTransfer().writeString(shopName).send("bss:singleshop_buy");
        });

        val bgRectangle = new CarvedRectangle()
                .setSize(new V3(600, 400))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleText, descriptionText, priceText, image, buyButton);

        addChild(bgRectangle);
    }

}
