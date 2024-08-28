package dev.matswuuu.beeswarm;

import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class Screen extends GuiScreen {

    public Screen() {
        val backgroundElement = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(296, 800))
                .setOriginAndAlign(Relative.CENTER);

        addChild(backgroundElement);
    }

}
