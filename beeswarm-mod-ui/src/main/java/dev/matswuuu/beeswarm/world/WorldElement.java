package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import lombok.*;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.carved.CarvedRectangle;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class WorldElement extends VerticalLayout {

    boolean unlocked;

    public WorldElement(String name,
                        String localizedName,
                        String description,
                        boolean unlocked) {
        this.unlocked = unlocked;

        val imageText = new Text(unlocked ? I18N.BEESWARM_WORLD_SCREEN_TELEPORT : "\uE346")
                .setScale(1.64)
                .setOriginAndAlign(Relative.CENTER)
                .setEnabled(!unlocked)
                .setInteractive(false);
        val imageCarved = new CarvedRectangle()
                .setColor(Palette.BLACK_0)
                .setSize(new V3(278, 144))
                .addChild(imageText);
        val image = new Image()
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GREY_MIDDLE_62)
                .setSize(new V3(278, 144))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(imageCarved);
        ImageUtil.setTexture(image, name + "-world-preview");

        image.registerEvent(HoverEvent.class, event -> {
            val hover = event.isHover();
            imageCarved.smoothChangeColor(hover ? Palette.BLACK_62 : Palette.BLACK_0, Animation.DEFAULT_ANIMATION_SPEED);
            SimpleAnimation.playScale(
                    image,
                    hover ? new V3(1.04, 1.04) : new V3(1, 1),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );

            if (event.isHover()) {
                Animation.play(imageText, "text", 0.13, (e, progress) -> {
                    if (unlocked) e.setEnabled(true).setAlpha(progress);
                });
            } else {
                Animation.play(imageText, "text", 0.13, (e, progress) -> {
                    if (unlocked) imageText.setAlpha(1 - progress);
                }).onComplete(e -> imageText.setEnabled(!unlocked));
            }
        });
        if (unlocked) {
            image.registerEvent(MouseLeftReleaseEvent.class, event -> {
                Enginex.getCurrentScreen().close();
                CommandUtils.sendCommand("world", name);
            });
        }

        val locationNameText = new Text(localizedName);
        val descriptionText = new Text(description)
                .setColor(MinecraftColor.MINECRAFT_7);
        val smallLockText = new Text(unlocked ? "\uE0EB" : "\uE347")
                .setOriginAndAlign(Relative.TOP_RIGHT);

        val textContainer = new Container()
                .setSize(new V3(278, 16))
                .addChild(descriptionText, smallLockText);

        setSpacing(14);
        addChild(image, locationNameText, textContainer);
    }

}
