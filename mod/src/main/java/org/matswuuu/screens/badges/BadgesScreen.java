package org.matswuuu.screens.badges;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class BadgesScreen extends GuiScreen {
    public BadgesScreen(Flex flex) {
        val label = new Text("Достижения")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val scrollView = (VerticalScrollView<?>) new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(880, 500))
                .setPos(new V3(10, 10))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.TOP)
                .addChild(flex);

        val inventoryBgRectangle = new CarvedRectangle(2)
                .setSize(new V3(900, 520))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scrollView, label);

        addChild(inventoryBgRectangle);
    }
}
