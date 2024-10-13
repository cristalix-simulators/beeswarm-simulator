package dev.matswuuu.beeswarm.mod.screen.donate.element;

import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class SmallDonateElement extends AbstractDonateElement {

    public SmallDonateElement(String name,
                              String texture,
                              String localizedName,
                              String description,
                              String tooltip,
                              int price) {
        super(name, texture, localizedName, description, tooltip, price);

        image.setSize(new V3(32, 32))
                .setPos(new V3(12, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        descriptionText.setAutoSkip(110)
                .setPos(new V3(58, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        buyButton.setSize(new V3(104, 34))
                .setPos(new V3(0, -12))
                .setOriginAndAlign(Relative.BOTTOM);

        backgroundElement.setSize(new V3(174, 144))
                .setColor(Palette.GREY_DARK.alpha(0.62));
    }

}
