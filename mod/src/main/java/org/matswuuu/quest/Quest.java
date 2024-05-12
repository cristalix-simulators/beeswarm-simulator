package org.matswuuu.quest;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Quest extends CarvedRectangle {

    Map<String, QuestElement> elements = new HashMap<>();
    AbstractElement layout = new VerticalLayout(10)
            .setPos(new V3(20, 20))
            .setOriginAndAlign(Relative.LEFT);

    public Quest(String localizedName) {
        super(5, 2);

        val badgeNameText = new Text(localizedName)
                .setLineHeight(25)
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.TOP_LEFT);

        setSize(new V3(405, 60));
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
