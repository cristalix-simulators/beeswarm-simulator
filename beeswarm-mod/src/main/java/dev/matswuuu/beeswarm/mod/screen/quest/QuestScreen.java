package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.mod.element.screen.BookScreen;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.LayoutPriority;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestScreen extends BookScreen {

    List<List<Quest>> quests = new ArrayList<>();
    GridLayout layout;
    Text noQuestsText;

    public QuestScreen(int key, Collection<Quest> quests) {
        super(key);

        layout = new GridLayout(LayoutPriority.HORIZONTAL, 1, 2, 120)
                .setPos(new V3(94, 32))
                .setOriginAndAlign(Relative.TOP_LEFT);

        noQuestsText = new Text("beeswarm.quest.screen.no-active")
                .setAutoSkip(100)
                .setScale(2)
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setAlign(new V3(0.26, 0.44))
                .setOrigin(Relative.CENTER);

        backgroundElement.setSize(new V3(1248, 660))
                .addChild(layout, noQuestsText);

        for (val quest : quests)
            addQuest(quest);
    }

    @Override
    protected void move(int index) {
        noQuestsText.setEnabled(quests.isEmpty());
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != quests.size() - 1 && !quests.isEmpty());

        if (!quests.isEmpty()) {
            this.index = index;

            layout.clearChilds();
            for (val e : quests.get(index))
                layout.addChild(e);
        }
    }

    @Override
    public void clearElements() {
        quests.clear();
        layout.clearChilds();
    }

    private void addQuest(Quest quest) {
        if (quests.isEmpty()) quests.add(new ArrayList<>());

        var list = quests.get(quests.size() - 1);
        val size = list.size();
        if (size == 2 ||
                size == 1 && list.get(0).getRequirements().size() > 4 ||
                size == 1 && quest.getRequirements().size() > 4
        ) {
            list = new ArrayList<>();
            quests.add(list);
        }

        list.add(quest);
    }

}
