package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.element.screen.BookScreen;
import dev.matswuuu.beeswarm.screen.badge.Badge;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestScreen extends BookScreen {

    List<List<Quest>> quests = new ArrayList<>();
    VerticalLayout layout;

    public QuestScreen(int key, Collection<Quest> quests) {
        super(key);

        layout = new VerticalLayout()
                .setPos(new V3(94, 32))
                .setOriginAndAlign(Relative.TOP_LEFT);

        backgroundElement.setSize(new V3(1248, 660))
                .addChild(layout);

        for (val quest : quests)
            addQuest(quest);
    }

    @Override
    protected void move(int index) {
        this.index = index;
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != quests.size() - 1);

        layout.clearChilds();
        for (val e : quests.get(index))
            layout.addChild(e);
    }

    protected void addQuest(Quest quest) {
        if (quests.isEmpty()) quests.add(new ArrayList<>());

        var list = quests.get(quests.size() - 1);
        if (list.size() == 2 ||
                (list.size() == 1 && list.get(0).getRequirements().size() > 4)) {
            list = new ArrayList<>();
            quests.add(list);
        }

        list.add(quest);
    }

    public void clearElements() {
        quests.clear();
        layout.clearChilds();
    }

}
