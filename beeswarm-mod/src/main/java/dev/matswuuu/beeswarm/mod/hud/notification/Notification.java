package dev.matswuuu.beeswarm.mod.hud.notification;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.SimpleDateFormat;
import java.util.Date;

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
        addChild(text);

        val date = new Date();
        val format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setTooltip(format.format(date));
    }

}
