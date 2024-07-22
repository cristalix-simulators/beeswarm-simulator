package dev.matswuuu.beeswarm.structure.blender.screen;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.structure.blender.BlenderItem;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;
import dev.matswuuu.sprukkit.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;
import ru.cristalix.i18n.I18n;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BlenderCraftScreen extends GuiScreen {

    public BlenderCraftScreen(BlenderItem item, long timeCompleted, int total) {
        val completed = timeCompleted / 1_000 / 60 / 5;
        val amountText = new Text(Utils.formatNumber(completed) + "/" + Utils.formatNumber(total))
                .setScale(new V3(1.1, 1.1))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        val itemImage = new Image(item.getName())
                .setSize(new V3(125, 125))
                .setPos(new V3(30, -20))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(amountText);

        val itemNameText = new Text(item.getLocalizedName())
                .setScale(new V3(1.5, 1.5))
                .setPos(new V3(0, -40))
                .setOriginAndAlign(Relative.TOP);
        val progressBar = new ProgressBar().setAutoTextOnTimer(true);
        progressBar.setColor(Palette.GREEN_LIGHT)
                .setSize(new V3(300, 30))
                .setPos(new V3(-30, 0))
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(itemNameText);
        val current = System.currentTimeMillis();
        progressBar.setTimer(current - timeCompleted, current + total * 1_000 * 60 * 5L - timeCompleted);
        progressBar.getBar().setColor(Palette.RED_LIGHT);
        progressBar.onChangeProgress((e, p) -> {
            if (p == 0) close();
        });

        val endButton = new Button("beeswarm.structure.blender.end", ButtonColor.RED)
                .setSize(new V3(130, 40))
                .setPos(new V3(-110, -20))
                .setOriginAndAlign(Relative.BOTTOM)
                .setTooltip("beeswarm.structure.blender.end2");
        endButton.onLeftClick(e -> {
            new AdvancedModTransfer().send("bss:blender_end");
            close();
        });
        val speedButton = new Button("beeswarm.structure.blender.speed", ButtonColor.ORANGE)
                .setSize(new V3(130, 40))
                .setPos(new V3(110, -20))
                .setOriginAndAlign(Relative.BOTTOM)
                .setTooltip(I18n.of("beeswarm.structure.blender.speed2", total));
        speedButton.onLeftClick(e -> {
            new AdvancedModTransfer().send("bss:blender_speed");
            close();
        });

        val bgRectangle = new CarvedRectangle(5)
                .setSize(new V3(550, 240))
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(itemImage, progressBar, endButton, speedButton);

        addChild(bgRectangle);
    }

}
