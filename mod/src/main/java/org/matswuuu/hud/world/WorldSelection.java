package org.matswuuu.hud.world;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelection extends GuiScreen {

    public static final int key = Keyboard.KEY_1;

    AbstractElement layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 3, 30)
            .setOriginAndAlign(Relative.CENTER);
    Container container = new Container();

    public WorldSelection() {
        val label = new Text("beeswarm.world.screen.locations")
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -60))
                .setOriginAndAlign(Relative.TOP_LEFT);

        container.setSize(new V3(1_020, 840))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, label);

        addChild(container);
    }

    public void addWorld(String worldName, String localizedName) {
        val localizedNameElement = new Text(localizedName)
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -40))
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
                .setSize(new V3(320, 260))
                .addChild(localizedNameElement, mask);

        layout.addChild(carved);
    }

    public void unlock(String worldName, boolean available) {
        if (!available) return;

        val mask = (Mask) layout.getElementById(worldName);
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

        Animation.play(container, "show", 0.2, (e, progress) -> {
            val scale = 0.75 + 0.25 * progress;

            e.setAlpha(progress).getScale().set(scale);
        });
    }

    @Override
    public void close() {
        val clip = Animation.play(container, "close", 0.15, (e, progress) -> {
            val alpha = 1 - progress;
            val scale = 1 - 0.3 * progress;

            e.setAlpha(alpha).getScale().set(scale);
        });

        clip.onComplete(element -> super.close());
    }

}
