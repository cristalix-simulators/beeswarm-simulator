package org.matswuuu.inventory.badges;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeElement extends CarvedRectangle {
    ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setColor(Palette.GREEN_LIGHT)
            .setSize(new V3(380, 30))
            .setPos(new V3(0, -15))
            .setOriginAndAlign(Relative.BOTTOM);

    public BadgeElement(String badgeName, String stats, List<Integer> buffValues) {
        super(5, 0);

        val badgeNameText = new Text(badgeName)
                .setLineHeight(24.0)
                .setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val statsText = new Text(stats)
                .setLineHeight(24.0)
                .setPos(new V3(-20, 0))
                .setOriginAndAlign(Relative.RIGHT);

        val layout = new HorizontalLayout(10)
                .setPos(new V3(10, 50))
                .setOriginAndAlign(Relative.TOP_LEFT);
        for (val value : buffValues)
            layout.addChild(createBuffRectangle(value));

        setSize(new V3(400, 150));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(progressBar, badgeNameText, statsText, layout);
    }

    private AbstractElement createBuffRectangle(int value) {
        val text = new Text(String.valueOf(value))
                .setOriginAndAlign(Relative.CENTER);

        return new CarvedRectangle(5, 0)
                .setSize(new V3(40, 30))
                .setColor(Palette.BLUE_LIGHT)
                .addChild(text);
    }
}
