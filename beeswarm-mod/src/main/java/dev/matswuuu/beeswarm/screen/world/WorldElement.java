package dev.matswuuu.beeswarm.screen.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.utils.CommandUtils;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class WorldElement extends Container {

    public WorldElement(boolean locked, String name, String locationName,
                        String locationDescription) {
        val imageText = new Text(locked ? "\uE346" : I18N.BEESWARM_WORLD_SCREEN_TELEPORT)
                .setScale(1.32)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(locked);
        val image = new Image(name + "-world-preview")
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setSize(new V3(278, 144))
                .addChild(imageText)
                .setInteractive(false);
        val imageCarved = new CarvedRectangle()
                .setSize(new V3(278, 144))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setOriginAndAlign(Relative.TOP)
                .addChild(image, imageText);

        imageCarved.registerEvent(HoverEvent.class, event -> {
            if (!locked) {
                val state = event.isHover();
                imageText.setEnabled(state);
                imageCarved.smoothChangeColor((state ?
                        Palette.GREY_MIDDLE : Palette.GREY_DARK).alpha(0.62), 0.15);
            }
        });
        if (!locked) {
            imageCarved.registerEvent(MouseLeftReleaseEvent.class, event -> {
                Enginex.getCurrentScreen().close();
                CommandUtils.sendCommand("world", name);
            });
        }

        val locationNameText = new Text(locationName)
                .setPos(new V3(2, 160))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val descriptionText = new Text(locationDescription)
                .setPos(new V3(2, 184))
                .setColor(Palette.GREY_LIGHT)
                .setOriginAndAlign(Relative.TOP_LEFT);

        val smallLockText = new Text(locked ? "\uE347" : "\uE0EB")
                .setPos(new V3(-2, 184))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        setSize(new V3(278, 208));
        setPos(new V3(0, 1));
        addChild(imageCarved, locationNameText, descriptionText, smallLockText);
    }

}
