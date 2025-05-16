package dev.matswuuu.beeswarm.mod.screen.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.CommandUtils;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Rectangle;

public class WorldElement extends CarvedRectangle {

    public WorldElement(boolean locked, String name, String locationName,
                        String locationDescription) {
        val imageText = new Text(locked ? "\uE346" : I18N.BEESWARM_WORLD_SCREEN_TELEPORT)
                .setScale(1.64)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(locked)
                .setInteractive(false);
        val imageCarved = new CarvedRectangle()
                .setColor(Palette.BLACK.alpha(0.1))
                .setSize(new V3(278, 144))
                .addChild(imageText);
        val image = new Image(name + "-world-preview")
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GREY_MIDDLE.alpha(0.62))
                .setSize(new V3(278, 144))
                .setOrigin(Relative.CENTER)
                .setAlign(new V3(0.5, 0.3))
                .addChild(imageCarved);

        image.registerEvent(HoverEvent.class, event -> {
            Animation.stop(image, "scale");
            if (event.isHover()) {
                imageCarved.smoothChangeColor(Palette.BLACK.alpha(0.62), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> e.setScale(1 + 0.04 * progress));
                Animation.play(imageText, "text", 0.2, (e, progress) -> {
                    if (!locked) e.setEnabled(true).setAlpha(progress);
                });
            } else {
                imageCarved.smoothChangeColor(Palette.BLACK.alpha(0.1), 0.15);
                Animation.play(image, "scale", 0.15, (e, progress) -> e.setScale(1 + 0.04 * (1 - progress)));
                Animation.play(imageText, "text", 0.2, (e, progress) -> {
                    if (!locked) imageText.setAlpha(1 - progress);
                }).onComplete(e -> imageText.setEnabled(locked));
            }
        });
        if (!locked) {
            image.registerEvent(MouseLeftReleaseEvent.class, event -> {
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

        setColor(Palette.WHITE.alpha(0));
        setSize(new V3(278, 208));
        setPos(new V3(0, 1));
        setOriginAndAlign(Relative.TOP);
        addChild(image, locationNameText, descriptionText, smallLockText);
    }

}
