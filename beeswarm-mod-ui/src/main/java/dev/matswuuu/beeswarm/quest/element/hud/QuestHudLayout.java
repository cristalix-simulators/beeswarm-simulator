package dev.matswuuu.beeswarm.quest.element.hud;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.QuestService;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestHudLayout extends VerticalLayout {

    Map<String, QuestHudElement> questMap = new HashMap<>();
    QuestService questService;

    public QuestHudLayout(QuestService questService) {
        this.questService = questService;

        setSpacing(10);
        setPos(new V3(-16, 16));
        setOriginAndAlign(Relative.TOP_RIGHT);
        registerEvent(SocialsUpdateStateEvent.class, event -> {
            val menuOpened = event.isMenuOpened();
            setPos(menuOpened ? new V3(-80, 16) : new V3(-16, 16));
        });
    }

    public void addQuest(QuestData questData) {
        val element = new QuestHudElement(questService, questData);
        questMap.put(questData.getKey(), element);
        addChild(element);
    }

    public void removeQuest(String questKey) {
        val element = questMap.remove(questKey);
        removeChild(element);
    }

    public void updateQuest(String questKey, Map<String, Double> requirementsProgress) {
        val element = questMap.get(questKey);
        if (element == null) return;
        element.updateProgress(requirementsProgress);
    }

    public void pin(String questKey) {
        val element = questMap.get(questKey);
        element.setEnabled(true);
    }

    public void unpin(String questKey) {
        val element = questMap.get(questKey);
        element.setEnabled(false);
    }

    public void collapse(String questKey) {
        val element = questMap.get(questKey);
        element.collapse();
    }

    public void expand(String questKey) {
        val element = questMap.get(questKey);
        element.expand();
    }

}
