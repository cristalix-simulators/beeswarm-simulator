package dev.matswuuu.beeswarm.quest;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestScreen extends GuiScreen {

    public static final int key = Keyboard.KEY_2;

    CarvedRectangle bgRectangle = new CarvedRectangle();

    public QuestScreen(GridLayout container) {
        val label = new Text("beeswarm.quest.screen.quests")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val scrollView = new VerticalScrollView<GridLayout>()
                .setSize(new V3(840, 420))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(container);

        bgRectangle.setSize(new V3(880, 460))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scrollView, label);

        addChild(bgRectangle);
    }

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
        super.open();

        Animation.play(bgRectangle, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            e.setAlpha(progress).getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(bgRectangle, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
