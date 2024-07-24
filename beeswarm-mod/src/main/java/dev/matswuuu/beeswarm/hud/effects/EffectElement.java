package dev.matswuuu.beeswarm.hud.effects;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectElement extends CarvedRectangle {

    final String name;

    int amount;
    long start;
    long end;

    public EffectElement(String name, String texture, int amount, long start, long end) {
        super(2, 0);
        this.name = name;
        this.amount = amount;
        this.start = start;
        this.end = end;

        val text = new Text()
                .setSize(new V3(15, 15))
                .setPos(new V3(10, 10))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);

        val progressBar = new ProgressBar(1)
                .setCarveSize(0)
                .setSize(new V3(38, 38))
                .setOriginAndAlign(Relative.CENTER)
                .setColor(new Color(0, 0, 0, 0))
                .setRotation(new V3(0, 0, -90));
        progressBar.getBar()
                .setCarveSize(1.5)
                .setOutline(1)
                .setColor(Palette.WHITE.alpha(0.3));

        val image = new Image(texture);
        image.setSize(new V3(35, 35))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, progressBar);

        setSize(new V3(45, 45));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(image);
    }

}
