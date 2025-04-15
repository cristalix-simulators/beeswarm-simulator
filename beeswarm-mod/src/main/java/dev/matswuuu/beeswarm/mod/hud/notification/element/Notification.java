package dev.matswuuu.beeswarm.mod.hud.notification.element;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.element.LayoutRescaleEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.C7xColor;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.ColorUtil;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Notification extends Container {

    String text;

    Text textElement;
    ProgressBar progressBar;

    @NonFinal
    int count = 1;

    public Notification(String text, Color progressBarColor) {
        this.text = text;
        textElement = new Text(text)
                .setAutoSkip(400);

        val layout = new VerticalLayout()
                .setCarveSize(2)
                .setInset(14)
                .setColor(Palette.BLACK_62)
                .setOutlineColor(Palette.GREY_28)
                .addChild(textElement);

        progressBar = new ProgressBar(1, 0, progressBarColor)
                .setCarveSize(0)
                .setColor(Palette.BLACK_28)
                .setPos(new V3(2, 0))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        progressBar.setTimer(TimeUnit.SECONDS.toMillis(7));

        setId(text);
        addChild(layout, progressBar);

        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            val size = event.getElement().getSize();
            setSize(size);
            progressBar.setSize(new V3(size.getX() - 4, 2));
        });
    }

    public void setCount(int count) {
        this.count = count;
        val i18n = Enginex.getClientApi().languageManager().getCurrentLocale().formatMessage(text);
        val value = count == 1 ? i18n : String.format("%s §7(x%s)", i18n, count);
        textElement.setValue(value);
    }

}
