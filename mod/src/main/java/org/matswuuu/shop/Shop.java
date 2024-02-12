package org.matswuuu.shop;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

import java.util.LinkedHashMap;

public class Shop extends GuiScreen {
    private final String shop;

    public Shop(ModTransfer data) {
        setAlpha(0.2);
        open();

        shop = data.readString();
        String buttonName = data.readString();
        int index = data.readInt();

        CarvedRectangle infoRectangle = (CarvedRectangle) new CarvedRectangle(5)
                .setSize(new V3(240, 300))
                .setPos(new V3(-20, -40))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.RIGHT);

        Text labelText = (Text) new Text("§l" + data.readString())
                .setPos(new V3(0, 15))
                .setOriginAndAlign(Relative.TOP);

        Text infoText = (Text) new Text(data.readString())
                .setAutoSkip(240)
                .setPos(new V3(0, 60))
                .setOriginAndAlign(Relative.TOP);

        Text priceText = (Text) new Text("§6" + data.readString())
                .setPos(new V3(0, 40))
                .setOriginAndAlign(Relative.TOP);

        Text descriptionText = (Text) new Text(data.readString())
                .setAutoSkip(240)
                .setPos(new V3(0, 150))
                .setOriginAndAlign(Relative.TOP);

        LinkedHashMap<String, Integer> items = new LinkedHashMap<>();
        while (true) {
            try {
                String itemName = data.readString();
                double amount = data.readDouble();

                items.put(itemName, (int) amount);
            } catch (Exception ignore) {
                break;
            }
        }

        infoRectangle.addChild(labelText, infoText, priceText, descriptionText);

        Button closeButton = (Button) new Button("Закрыть")
                .setPos(new V3(0, -80))
                .setColor(Palette.RED)
                .setOriginAndAlign(Relative.BOTTOM);

        Button previousButton = (Button) new Button("\uE42F")
                .setPos(new V3(-130, -130))
                .setColor(Palette.BLUE)
                .setOriginAndAlign(Relative.BOTTOM);
        previousButton.onLeftClick(e -> send(index - 1));

        Button nextButton = (Button) new Button("\uE430")
                .setPos(new V3(130, -130))
                .setColor(Palette.BLUE)
                .setOriginAndAlign(Relative.BOTTOM);
        nextButton.onLeftClick(e -> send(index + 1));

        Button buyButton = (Button) new Button(buttonName)
                .setPos(new V3(0, -130))
                .setColor(Palette.GREEN)
                .setOriginAndAlign(Relative.BOTTOM);
        buyButton.onLeftClick(e -> {
            close();
            new ModTransfer()
                    .writeString(shop)
                    .writeInt(index)
                    .send("beeswarm:shop_buy");
        });

        closeButton.onLeftClick(e -> close());

        Overlay.add(closeButton, previousButton, nextButton, buyButton, infoRectangle);
        onClose(e -> Overlay.remove(previousButton, nextButton, buyButton, closeButton, infoRectangle));
    }

    private void send(int index) {
        new ModTransfer()
                .writeString(shop)
                .writeInt(index)
                .send("beeswarm:shop_scroll");
    }
}
