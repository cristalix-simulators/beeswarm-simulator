package dev.matswuuu.beeswarm.badge;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeScreen extends AdvancedGuiScreen {


    public BadgeScreen(Flex flex) {
        key = Keyboard.KEY_3;

        val label = new Text("beeswarm.badges.screen.badges")
                .setPos(new V3(0, -30))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val scrollView = new VerticalScrollView<Flex>()
                .setSize(new V3(840, 420))
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(flex);

        backgroundElement = new CarvedRectangle()
                .setSize(new V3(880, 460))
                .setColor(Palette.GREY_DARK.alpha(0.3))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(scrollView, label);

        addChild(backgroundElement);
    }

}
