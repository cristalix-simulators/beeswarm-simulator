package dev.matswuuu.beeswarm.mod.service.hud.notification;

import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.element.LayoutRescaleEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class Notification extends Container {

    public Notification(String text, Color color) {
        val textElement = new Text(text)
                .setAutoSkip(200);
        val layout = new VerticalLayout()
                .setInset(14)
                .setColor(Palette.BLACK_62)
                .addChild(textElement);

        val progressBar = new ProgressBar(1, 0, color)
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.setTimer(7);

        addChild(layout, progressBar);

        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            setSize(event.getElement().getSize());
        });
    }

}
