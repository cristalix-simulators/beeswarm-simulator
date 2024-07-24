package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestScreen extends AdvancedGuiScreen {

    public QuestScreen(GridLayout container) {
        key = Keyboard.KEY_2;

        val label = new Text("beeswarm.quest.screen.quests")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val scrollView = new VerticalScrollView<GridLayout>()
                .setSize(new V3(840, 420))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(container);

        backgroundElement = new CarvedRectangle().setSize(new V3(880, 460))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scrollView, label);

        addChild(backgroundElement);
    }

}
