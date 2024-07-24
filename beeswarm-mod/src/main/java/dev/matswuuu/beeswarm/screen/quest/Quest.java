package dev.matswuuu.beeswarm.screen.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Quest extends CarvedRectangle {

    Map<String, QuestElement> elements = new HashMap<>();
    VerticalLayout layout;

    public Quest(String localizedName) {
        layout = new VerticalLayout(10)
                .setPos(new V3(20, 30))
                .setOriginAndAlign(Relative.LEFT);
        val badgeNameText = new Text(localizedName)
                .setAutoSkip(200)
                .setLineHeight(22)
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(0, 25))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(405, 90));
        setColor(Palette.BLACK.alpha(0.3));
        addChild(badgeNameText, layout);
    }

    public void addElement(String key, QuestElement element) {
        elements.put(key, element);
        size.setY(size.getY() + 120);
        layout.addChild(element);
    }

    public void update(Map<String, Double> completed) {
        for (val e : completed.entrySet())
            elements.get(e.getKey()).update(e.getValue());
    }

    public enum State {
        IN_PROGRESS,
        COMPLETED,
        FINISHED
    }

}
