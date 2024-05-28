package org.matswuuu.hud.effects;

import dev.xdark.clientapi.gui.Screen;
import dev.xdark.clientapi.gui.ingame.ChatScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.renderer.TooltipData;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectsHud {

    AbstractElement flex = new Flex(LayoutPriority.HORIZONTAL, 500, 5, 5)
            .setOriginAndAlign(Relative.TOP_RIGHT)
            .setPos(new V3(5, 5))
            .setEnabled(false);

    public EffectsHud() {
        Overlay.add(flex);
    }

    public EffectContainer add(String texture) {
        if (!flex.isEnabled()) flex.setEnabled(true);

        val text = new Text();
        text.setSize(new V3(15, 15))
                .setPos(new V3(10, 10))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val progressBar = new ProgressBar(1);
        progressBar.setCarveSize(0)
                .setSize(new V3(38, 38))
                .setOriginAndAlign(Relative.CENTER)
                .setColor(new Color(0, 0, 0, 0))
                .setRotation(new V3(0, 0, -90));
        progressBar.getBar()
                .setCarveSize(1.5)
                .setOutline(1)
                .setColor(Palette.WHITE.alpha(0.3));

        val image = new Image("textures/" + texture);
        image.setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, progressBar);

        val bgRectangle = new CarvedRectangle(2, 0)
                .setSize(new V3(45, 45))
                .setColor(Palette.BLACK.alpha(0.62))
                .addChild(image);

        flex.addChild(bgRectangle);
        flex.getSize().setX(50 * flex.getChildCount() + 10);

        return new EffectContainer(texture, text, progressBar, bgRectangle);
    }

    public void remove(EffectContainer container) {
        if (container == null) return;

        flex.removeChild(container.getBgRectangle())
                .setEnabled(!flex.getChilds().isEmpty());
        flex.getSize().setX(50 * flex.getChildCount() + 10);
    }

}
