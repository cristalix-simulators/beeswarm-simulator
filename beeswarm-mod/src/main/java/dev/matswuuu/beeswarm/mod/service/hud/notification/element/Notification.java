package dev.matswuuu.beeswarm.mod.service.hud.notification.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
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

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Notification extends Container {

    Text textElement;
    ProgressBar progressBar;

    @NonFinal
    int count = 1;

    public Notification(String text, Color color) {
        textElement = new Text(text)
                .setAutoSkip(400)
                .addFormatter(string -> count == 1 ? string : String.format("%s §7(x%s)", string, count));

        val layout = new VerticalLayout()
                .setCarveSize(2)
                .setInset(14)
                .setColor(Palette.BLACK_62)
                .addChild(textElement);

        progressBar = new ProgressBar(1, 0, color)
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

    public void setCount(int count) {
        this.count = count;
        textElement.setValue(textElement.getValue());
    }

}
