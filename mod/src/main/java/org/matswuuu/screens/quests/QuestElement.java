package org.matswuuu.screens.quests;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class QuestElement extends CarvedRectangle {
    final AbstractLayout layout = (AbstractLayout) new VerticalLayout(10).setPos(new V3(0, 60));
    final List<Requirement> requirements;

    public QuestElement(String localizedName, List<Requirement> requirements) {
        super(5, 0);
        this.requirements = requirements;

        val questNameText = new Text(localizedName)
                .setLineHeight(24.0)
                .setPos(new V3(0, 10))
                .setOriginAndAlign(Relative.TOP);

        for (val r : requirements)
            layout.addChild(r.getProgressBar());

        setSize(new V3(300, layout.getSize().getY() + 60));
        setColor(Palette.BLACK.alpha(0.62));

        addChild(questNameText, layout);
    }

    public void update(int index, double completed) {
        requirements.get(index).update(completed);
    }
}
