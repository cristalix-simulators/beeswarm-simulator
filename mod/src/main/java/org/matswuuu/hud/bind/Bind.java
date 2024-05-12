package org.matswuuu.hud.bind;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.consumer.EmptyConsumer;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Bind extends CarvedRectangle {

    int key;
    EmptyConsumer onKeyPress;

    public Bind(String keyName, int key, EmptyConsumer onKeyPress) {
        super(2);
        this.key = key;
        this.onKeyPress = onKeyPress;

        setSize(new V3(45, 45));
        setColor(Palette.BLACK.alpha(0.62));

        val text = (Text) new Text(keyName)
                .setSize(new V3(15, 15))
                .setPos(new V3(-5, -5))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        addChild(text);
    }

}
