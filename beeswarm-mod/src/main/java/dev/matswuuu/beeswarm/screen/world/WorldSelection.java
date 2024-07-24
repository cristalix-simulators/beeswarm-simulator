package dev.matswuuu.beeswarm.screen.world;

import dev.matswuuu.beeswarm.element.AdvancedGuiScreen;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldSelection extends AdvancedGuiScreen {

    GridLayout layout;

    public WorldSelection() {
        key = Keyboard.KEY_1;

        layout = new GridLayout(LayoutPriority.HORIZONTAL, 0, 3, 30)
                .setOriginAndAlign(Relative.CENTER);
        val label = new Text("beeswarm.world.screen.locations")
                .setScale(new V3(1.2, 1.2))
                .setPos(new V3(0, -60))
                .setOriginAndAlign(Relative.TOP_LEFT);
        backgroundElement = new Container()
                .setSize(new V3(1_020, 840))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, label);

        addChild(backgroundElement);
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

        val mask = new Mask(false, 5)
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
        mask.registerEvent(MouseLeftClickEvent.class, event -> {
            close();
            CommandUtils.sendCommand("world", worldName);
        });
        mask.registerEvent(HoverEvent.class, event -> {
            mask.smoothChangeColor(event.isHover() ?
                    ButtonColor.GREY.getHoverColor() : Palette.BLACK.alpha(0), 0.15);
        });
    }

}
