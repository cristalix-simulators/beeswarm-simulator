package org.matswuuu.structure.blender;

import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public abstract class BlenderBase extends GuiScreen {
    protected final Text closeText = (Text) new Text("\uE0EC")
            .setOriginAndAlign(Relative.CENTER)
            .setPos(new V3(3, 0))
            .setScale(new V3(1.1, 1.1));
    protected final Button closeButton = (Button) new Button(ButtonColor.RED)
            .setOutline(0)
            .setSize(new V3(30, 30))
            .setPos(new V3(-15, 15))
            .setTooltip("Закрыть")
            .setOriginAndAlign(Relative.TOP_RIGHT)
            .addChild(closeText);
    protected final AbstractElement label = new Text("Блендер")
            .setScale(new V3(1.2, 1.2))
            .setPos(new V3(0, -30))
            .setOriginAndAlign(Relative.TOP_LEFT);
    protected final AbstractElement bgRectangle = new CarvedRectangle(2)
            .setSize(new V3(600, 330))
            .setColor(Palette.GREY_DARK.alpha(0.5))
            .setOriginAndAlign(Relative.CENTER);
    protected final Image craftItemImage = (Image) new Image()
            .setSize(new V3(130, 130))
            .setPos(new V3(30, 60))
            .setOriginAndAlign(Relative.TOP_LEFT);

    protected final Text nameText = (Text) new Text()
            .setScale(new V3(1.5, 1.5))
            .setPos(new V3(0, 15))
            .setOriginAndAlign(Relative.TOP);

    protected BlenderBase() {
        closeButton.onLeftClick(e -> close());
    }
}
