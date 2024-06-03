package org.matswuuu.entity.amulet;

import dev.xdark.clientapi.gui.Screen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AmuletConfirmation extends GuiScreen {

    Container container = new Container();

    public AmuletConfirmation() {
        container.setSize(new V3(740, 700))
                .setOriginAndAlign(Relative.CENTER);

        addChild(container);
    }

    public AbstractElement createView(String name, String localizedName, String[] buffs) {
        val label = new Text(localizedName)
                .setLineHeight(22)
                .setAutoSkip(240)
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(0, 40))
                .setOriginAndAlign(Relative.TOP);

        val amulet = new Image(name)
                .setSize(new V3(225, 225))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.CENTER);

        val description = new Text(buffs)
                .setLineHeight(22)
                .setAutoSkip(240)
                .setPos(new V3(30, 155))
                .setOriginAndAlign(Relative.LEFT);

        val view = new CarvedRectangle()
                .setColor(Palette.GREY_DARK.alpha(0.62))
                .setSize(new V3(300, 470))
                .addChild(label, amulet, description);

        container.addChild(view);
        return view;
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
