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

import java.util.concurrent.TimeUnit;

public class Notification extends Container {

    public Notification(String text, Color color) {
        val textElement = new Text(text)
                .setAutoSkip(400);
        val layout = new VerticalLayout()
                .setCarveSize(2)
                .setInset(14)
                .setColor(Palette.BLACK_62)
                .addChild(textElement);

        val progressBar = new ProgressBar(1, 0, color)
                .setCarveSize(0)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        progressBar.setTimer(TimeUnit.SECONDS.toMillis(7));

        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);
        addChild(layout, progressBar);

        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            val size = event.getElement().getSize();
            setSize(size);
            progressBar.setSize(new V3(size.getX(), 2));
        });
    }

}
