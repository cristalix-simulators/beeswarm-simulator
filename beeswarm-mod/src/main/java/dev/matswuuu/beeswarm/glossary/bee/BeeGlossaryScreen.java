package dev.matswuuu.beeswarm.glossary.bee;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BeeGlossaryScreen extends GuiScreen {

    public static final int key = Keyboard.KEY_U;

    CarvedRectangle bgRectangle = new CarvedRectangle();

    public BeeGlossaryScreen(BeeGlossaryManager beeGlossaryManager, List<BeeElement> elements) {
        val grid = new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20);
        for (val e : elements) {
            val abilities = e.getAbilities();
            if (!abilities.isEmpty()) {
                val nameElement = e.getNameElement();
                nameElement.setTooltip("beeswarm.bee.abilities");
                nameElement.onHover((e1, state) ->
                        e.setColor(state ? Palette.GREY_DARK.alpha(0.3) : Palette.GREY_DARK.alpha(0.62)));
                nameElement.onLeftClick(e1 ->
                        beeGlossaryManager.openAbilities(abilities));
            }

            grid.addChild(e);
        }

        val scroll = new VerticalScrollView<GridLayout>()
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setSize(new V3(900, 580))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(grid);

        val label = new Text("beeswarm.hud.beeglossary")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        bgRectangle.setColor(Palette.GREY_DARK.alpha(0.3))
                .setSize(new V3(940, 620))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scroll, label);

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
