package org.matswuuu.utils;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WaitingScreen extends GuiScreen {

    AbstractElement text = new Text("\uF03A").setOriginAndAlign(Relative.CENTER);

    public WaitingScreen() {
        addChild(text);
    }

    @Override
    public void open() {
        super.open();

        Animation.play(text, "show", 0.2, (e, progress) -> {
            val scale = 1 + 14 * progress;

            e.setAlpha(progress).getScale().set(scale);
        });
    }

}
