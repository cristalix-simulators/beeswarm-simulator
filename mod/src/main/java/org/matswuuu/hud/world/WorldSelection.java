package org.matswuuu.hud.world;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelection extends GuiScreen {

    public static final int key = Keyboard.KEY_1;

    Flex flex = new Flex(LayoutPriority.HORIZONTAL, 1_080, 20, 30);
    AbstractElement bgRectangle = new Rectangle()
            .setColor(Palette.BLACK.alpha(0))
            .setSize(new V3(1_080, 750))
            .setOriginAndAlign(Relative.CENTER);

    public WorldSelection() {
        val scrollView = (VerticalScrollView<?>) new VerticalScrollView<Flex>()
                .setSize(new V3(1_080, 750))
                .addChild(flex);
        scrollView.getBar()
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .getSize().setX(7);
        scrollView.getHandle()
                .setColor(Palette.GREY_MIDDLE.alpha(0.5))
                .getSize().setX(7);

        val label = new Text("Локации")
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -40))
                .setOriginAndAlign(Relative.TOP_LEFT);

        bgRectangle.addChild(scrollView, label);
        addChild(bgRectangle);
    }

    public void addWorld(String worldName, String labelText, String descriptionText) {
        val label = new Text(labelText)
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -40))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        val description = new Text("§7" + descriptionText)
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        val image = new Image("textures/items/apple.png")
                .setSize(new V3(200, 150))
                .setOriginAndAlign(Relative.CENTER);

        val lockText = new Text("\uE346")
                .setId("lock")
                .setScale(new V3(2.5, 2.5))
                .setOriginAndAlign(Relative.CENTER);

        val mask = (Mask) new Mask(false, 5)
                .setOutlineColor(Palette.GREY_LIGHT)
                .setId(worldName)
                .setSize(new V3(320, 180))
                .addChild(image, lockText);

        val carved = new CarvedRectangle()
                .setColor(Palette.BLACK.alpha(0))
                .setSize(new V3(320 , 260))
                .addChild(label, description, mask);

        flex.addChild(carved);
    }

    public void unlock(String worldName, boolean available) {
        if (!available) return;

        val mask = (Mask) flex.getElementById(worldName);
        mask.removeChild(mask.getElementById("lock"));
        mask.onLeftClick(e -> {
            close();
            Utils.sendCommand("world", worldName);
        });
        mask.onHover((e, state) -> mask.smoothChangeColor(state ?
                ButtonColor.GREY.getHoverColor() : Palette.BLACK.alpha(0), 0.15));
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
