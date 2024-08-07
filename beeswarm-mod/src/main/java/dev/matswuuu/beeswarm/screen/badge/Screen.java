package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.element.screen.BindGuiScreen;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.CarvedRectangleRender;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.List;

public class Screen extends BindGuiScreen {

    Image backgroundElement;

    public Screen(int key) {
        super(key);

        val layout = new GridLayout(LayoutPriority.VERTICAL, 2, 2, 32, 124)
                .setPos(new V3(84, 54))
                .addChild(new Badge(), new Badge(), new Badge(), new Badge());

        val leftButton = new Image("left")
                .setSize(new V3(46, 34))
                .setPos(new V3(84, -84))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        val rightButton = new Image("right")
                .setSize(new V3(46, 34))
                .setPos(new V3(-84, -84))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        backgroundElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(layout, leftButton, rightButton);

        addChild(backgroundElement);
    }

    @Override
    public void open() {
        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

}
