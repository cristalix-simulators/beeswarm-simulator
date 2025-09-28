package dev.matswuuu.beeswarm.quest.element.menu;

import dev.matswuuu.beeswarm.BookScreen;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.tutorial.TutorialMenu;
import dev.matswuuu.beeswarm.tutorial.TutorialService;
import dev.matswuuu.beeswarm.util.TutorialId;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestMenu extends BookScreen implements TutorialMenu {

    LinkedHashMap<String, QuestElement> questMap = new LinkedHashMap<>();
    List<List<QuestElement>> quests = new ArrayList<>();
    GridLayout layout;
    Text noQuestsText;

    QuestService questService;

    public QuestMenu(int key, QuestService questService) {
        super(key);
        this.questService = questService;

        layout = new GridLayout(LayoutPriority.HORIZONTAL, 1, 2, 120)
                .setPos(new V3(94, 32))
                .setOriginAndAlign(Relative.TOP_LEFT);

        noQuestsText = new Text(I18N.BEESWARM_QUEST_SCREEN_NO_ACTIVE)
                .setAutoSkip(100)
                .setScale(2)
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setAlign(new V3(0.26, 0.44))
                .setOrigin(Relative.CENTER);

        rootElement.setSize(new V3(1248, 660))
                .addChild(layout, noQuestsText);

        init();
    }

    @Override
    public String getTutorialId() {
        return TutorialId.QUEST;
    }

    @Override
    protected void move(int index) {
        noQuestsText.setEnabled(quests.isEmpty());
        leftButton.setEnabled(index != 0);
        rightButton.setEnabled(index != quests.size() - 1 && !quests.isEmpty());

        if (!quests.isEmpty()) {
            this.index = index;

            layout.clearChildren();
            for (val e : quests.get(index)) {
                layout.addChild(e);
            }
        }
    }

    @Override
    public void open() {
        super.open();
        tryOpenTutorial();
    }

    private void update() {
        quests.clear();
        quests.add(new ArrayList<>());

        for (val element : questMap.values()) {
            var list = quests.get(quests.size() - 1);
            val size = list.size();
            if (size == 2 ||
                    size == 1 && list.get(0).getRequirementCount() > 4 ||
                    size == 1 && element.getRequirementCount() > 4
            ) {
                list = new ArrayList<>();
                quests.add(list);
            }

            list.add(element);
        }
    }

    public void addQuest(QuestData questData) {
        val element = new QuestElement(questService, questData);
        questMap.put(questData.getKey(), element);
        update();
    }

    public void removeQuest(String questKey) {
        questMap.remove(questKey);
        update();
    }

    public void updateQuest(String questKey, Map<String, Double> requirementsProgress) {
        val element = questMap.get(questKey);
        if (element == null) return;
        element.updateProgress(requirementsProgress);
    }

    public void pin(String questKey) {
        val element = questMap.get(questKey);
        element.pin();
    }

    public void unpin(String questKey) {
        val element = questMap.get(questKey);
        element.unpin();
    }

}

