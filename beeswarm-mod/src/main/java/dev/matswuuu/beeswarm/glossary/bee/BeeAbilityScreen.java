package dev.matswuuu.beeswarm.glossary.bee;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeAbilityScreen extends GuiScreen {

    CarvedRectangle bgRectangle = new CarvedRectangle();

    public BeeAbilityScreen(List<BeeAbilityElement> elements, BeeGlossaryScreen beeGlossaryScreen) {
        val grid = new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20);
        for (val e : elements)
            grid.addChild(e);

        val x = grid.getChildCount() > 1 ? 900 : 440;
        val scroll = new VerticalScrollView<GridLayout>()
                .setDisableBarOnInactive(true)
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setSize(new V3(x, 250))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(grid);

        val backButton = new Button("beeswarm.util.back", ButtonColor.RED)
                .setPos(new V3(0, 50))
                .setOriginAndAlign(Relative.BOTTOM);
        backButton.onLeftClick(e -> beeGlossaryScreen.open());

        val label = new Text("beeswarm.hud.beeabilityglossary")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        bgRectangle.setColor(Palette.GREY_DARK.alpha(0.3))
                .setSize(new V3(x + 40, 290))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scroll, backButton, label);

        addChild(bgRectangle);
    }

    @Override
    public void keyTyped(Screen screen, char c, int code) {
        if ((code == 1) || (code == BeeGlossaryScreen.key)) {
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
