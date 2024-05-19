package org.matswuuu.utils.notification;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.text.SimpleDateFormat;
import java.util.Date;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Notification extends CarvedRectangle {

    public Notification(String message) {
        super(3, 2);

        val text = new Text(message)
                .setAutoSkip(330)
                .setOriginAndAlign(Relative.CENTER);

        setSize(new V3(300, 40));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(text);

        val date = new Date();
        val format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        setTooltip(format.format(date));
    }

}
