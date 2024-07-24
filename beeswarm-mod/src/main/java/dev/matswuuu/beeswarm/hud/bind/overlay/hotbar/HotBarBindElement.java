package dev.matswuuu.beeswarm.hud.bind.overlay.hotbar;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class HotBarBindElement extends OverlayBindElement {

    public HotBarBindElement(int index, String keyName, String imagePath) {
        super(index);
        setSize(new V3(45, 45));
        setColor(Palette.BLACK.alpha(0.62));

        val image = new Image(imagePath)
                .setSize(new V3(30, 30))
                .setOriginAndAlign(Relative.CENTER);

        val text = new Text(keyName)
                .setSize(new V3(15, 15))
                .setPos(new V3(-5, -5))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        addChild(image, text);
    }

}
