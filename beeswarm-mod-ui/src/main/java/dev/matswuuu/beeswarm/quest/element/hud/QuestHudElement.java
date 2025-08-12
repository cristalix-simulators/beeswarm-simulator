package dev.matswuuu.beeswarm.quest.element.hud;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.QuestService;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestHudElement extends VerticalLayout {

    Map<String, QuestHudRequirementElement> requirementMap = new HashMap<>();

    Text stateText;
    VerticalLayout requirementLayout;

    public QuestHudElement(QuestService questService, QuestData questData) {
        val title = String.format(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN, questData.getKey());
        val titleText = new Text(title)
                .setOriginAndAlign(Relative.LEFT);

        this.stateText = new Text();
        stateText.registerEvent(MouseLeftClickEvent.class, event ->
                questService.handleCollapse(questData.getKey()));

        val unpinText = new Text(I18N.BEESWARM_QUEST_HUD_UNPIN)
                .setTooltip(I18N.BEESWARM_QUEST_HUD_UNPIN_TOOLTIP, true);
        unpinText.registerEvent(MouseLeftClickEvent.class, event ->
                questService.handlePin(questData.getKey()));

        val rightLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(stateText, unpinText);
        val textContainer = new Container()
                .setSize(new V3(280, 16 ))
                .addChild(titleText, rightLayout);

        this.requirementLayout = new VerticalLayout()
                .setSpacing(10);

        setInset(14);
        setSpacing(14);
        setColor(Palette.BLACK_62);
        addChild(textContainer, requirementLayout);

        for (val requirement : questData.getRequirements()) {
            val element = new QuestHudRequirementElement(requirement);
            requirementMap.put(requirement.getId(), element);
            requirementLayout.addChild(element);
        }
    }

    public void updateProgress(Map<String, Double> requirementsProgress) {
        for (val e : requirementsProgress.entrySet()) {
            val id = e.getKey();
            val completed = e.getValue();
            val element = requirementMap.get(id);
            element.updateProgress(completed);
        }
    }

    public void collapse() {
        stateText.setValue(I18N.BEESWARM_QUEST_HUD_EXPAND)
                .setTooltip(I18N.BEESWARM_QUEST_HUD_EXPAND_TOOLTIP, true);
        requirementLayout.setEnabled(false);
    }

    public void expand() {
        stateText.setValue(I18N.BEESWARM_QUEST_HUD_COLLAPSE)
                .setTooltip(I18N.BEESWARM_QUEST_HUD_COLLAPSE_TOOLTIP, true);
        requirementLayout.setEnabled(true);
    }

}
