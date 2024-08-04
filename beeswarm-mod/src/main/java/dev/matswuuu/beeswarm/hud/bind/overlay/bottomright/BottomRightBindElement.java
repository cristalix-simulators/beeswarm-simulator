package dev.matswuuu.beeswarm.hud.bind.overlay.bottomright;

import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import lombok.val;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class BottomRightBindElement extends OverlayBindElement {

    public BottomRightBindElement(int index, String description, String keyName) {
        super(index);
        val descriptionElement = new Text(description)
                .setId("description")
                .setPos(new V3(-170, 0))
                .setOriginAndAlign(Relative.LEFT);

        val keyElement = new Text("[" + keyName + "]")
                .setPos(new V3(1, 0))
                .setColor(Palette.YELLOW_LIGHT)
                .setOriginAndAlign(Relative.CENTER);

        setOutlineColor(Palette.GREY_DARK);
        setColor(Palette.BLACK.alpha(0.62));
        setSize(new V3(38, 26));
        addChild(descriptionElement, keyElement);
    }

}
