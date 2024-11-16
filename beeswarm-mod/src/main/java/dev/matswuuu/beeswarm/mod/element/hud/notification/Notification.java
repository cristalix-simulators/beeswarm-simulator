package dev.matswuuu.beeswarm.mod.element.hud.notification;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Notification extends CarvedRectangle {

    public Notification(String message) {
        val text = new Text(message)
                .setLineHeight(22)
                .setAutoSkip(330)
                .setOriginAndAlign(Relative.CENTER);

        val textSize = text.getSize();
        setSize(new V3(textSize.getX() + 25, textSize.getY() + 15));
        setColor(Palette.BLACK.alpha(0.62));
        setOutlineColor(Palette.GREY.alpha(0.28));
        addChild(text);
    }

}
