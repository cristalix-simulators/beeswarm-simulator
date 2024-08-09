package dev.matswuuu.beeswarm.screen.donate.element;

import lombok.val;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class MediumDonateElement extends AbstractDonateElement {

    public MediumDonateElement(String name, String texture, String description,
                               String tooltip, int price) {
        super(name, texture, description, tooltip, price);

        image.setSize(new V3(42, 42))
                .setPos(new V3(12, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        descriptionText.setAutoSkip(275)
                .setPos(new V3(68, 12))
                .setOriginAndAlign(Relative.TOP_LEFT);
        buyButton.setSize(new V3(104, 34))
                .setPos(new V3(-12, -12))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        backgroundElement.setSize(new V3(364, 120))
                .setColor(Palette.GREY_DARK.alpha(0.62));
    }

}
