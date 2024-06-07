package org.matswuuu.hud.overlay;

import lombok.val;
import org.matswuuu.bind.AbstractBind;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

public class HudElement extends AbstractBind {

    public HudElement(int key, EmptyConsumer onKeyPress, String description, String keyName) {
        super(key, onKeyPress);

        val descriptionElement = new Text(description)
                .setPos(new V3(-170, 0))
                .setOriginAndAlign(Relative.LEFT);

        val keyElement = new Text("[" + keyName + "]")
                .setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        val carved = new CarvedRectangle(2)
                .setOutlineColor(Palette.GREY_DARK)
                .setColor(Palette.BLACK.alpha(0.62))
                .setSize(new V3(38, 26))
                .addChild(descriptionElement, keyElement);
    }

}
