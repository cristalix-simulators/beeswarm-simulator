package dev.matswuuu.beeswarm.element;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.GuiScreen;

@Getter
@SuppressWarnings({"rawtypes", "unchecked"})
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AdvancedGuiScreen extends GuiScreen {

    int key;
    AbstractElement backgroundElement;

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == key)) {
            close();
        } else {
            val focusedElement = Enginex.getHoverController().getFocusedElement();
            if (focusedElement != null) focusedElement.keyPress(code);
        }
    }

    @Override
    public void open() {
        if (Animation.hasAnimation(backgroundElement, "open")) return;

        super.open();
        Animation.play(backgroundElement, "open", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;
            e.setAlpha(alpha).setScale(scale);
        });
    }

    @Override
    public void close() {
        if (Animation.hasAnimation(backgroundElement, "close")) return;

        val clip = Animation.play(backgroundElement, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;
            e.setAlpha(alpha).setScale(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
