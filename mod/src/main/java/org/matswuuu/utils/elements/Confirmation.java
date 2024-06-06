package org.matswuuu.utils.elements;

import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.function.Consumer;

public class Confirmation extends GuiScreen {

    public Confirmation(Consumer<Button> confirm, String text) {
        val confirmButton = new Button("beeswarm.util.confirm", ButtonColor.GREEN)
                .setCarveSize(5)
                .setOutline(0)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setSize(new V3(150, 40))
                .setPos(new V3(15, -15));
        confirmButton.onLeftClick(confirm);
        confirmButton.onLeftMouseReleased(e -> close());

        val cancelButton = new Button("beeswarm.util.deny", ButtonColor.RED)
                .setCarveSize(5)
                .setOutline(0)
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setSize(new V3(150, 40))
                .setPos(new V3(-15, -15));
        cancelButton.onLeftMouseReleased(e -> close());

        val textElement = new Text(text)
                .setSize(new V3(350, 95))
                .setPos(new V3(0, 20))
                .setOriginAndAlign(Relative.TOP);

        val bgRectangle = new CarvedRectangle(5)
                .setSize(new V3(350, 130))
                .setColor(Palette.GREY_DARK.alpha(0.6))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(confirmButton, cancelButton, textElement);

        addChild(bgRectangle);
    }
}
