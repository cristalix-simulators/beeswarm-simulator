package dev.matswuuu.beeswarm.quest.element.screen;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.QuestService;
import dev.matswuuu.beeswarm.quest.element.hud.QuestHudRequirementElement;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestElement extends AbstractLayout<QuestElement> {

    Map<String, QuestRequirementElement> requirementMap = new HashMap<>();

    Text nameText;
    Text pinText;
    GridLayout requirementsLayout;

    public QuestElement(QuestService questService, QuestData questData) {
        val localizedName = String.format(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN, questData.getKey());
        nameText = new Text(localizedName)
                .setAutoSkip(300)
                .setScale(1.24)
                .setColor(Palette.GREY_DARK_86)
                .setOriginAndAlign(Relative.LEFT);
        pinText = new Text()
                .setScale(1.24)
                .setColor(Palette.GREY_DARK_86)
                .setOriginAndAlign(Relative.RIGHT);
        pinText.registerEvent(MouseLeftClickEvent.class, event -> questService.handlePin(questData.getKey()));

        val textContainer = new Container()
                .setSize(new V3(446, 16))
                .setAlign(Relative.TOP)
                .addChild(nameText, pinText);

        requirementsLayout = new GridLayout(LayoutPriority.VERTICAL, 4, 2, 8, 140);
        for (val requirementData : questData.getRequirements()) {
            val element = new QuestRequirementElement(requirementData);
            requirementMap.put(requirementData.getId(), element);
            requirementsLayout.addChild(element);
        }
        val layout = new VerticalLayout()
                .setSpacing(24)
                .setPos(new V3(24, 0))
                .addChild(textContainer, requirementsLayout);

        setColor(Palette.WHITE_0);
        addChild(layout);
    }

    @Override
    protected void rescale() {
        setSize(new V3(470, 24 +
                nameText.getSize().getY() * 1.32 +
                requirementsLayout.getSize().getY())
        );
    }

    public void updateProgress(Map<String, Double> requirementsProgress) {
        for (val e : requirementsProgress.entrySet()) {
            val id = e.getKey();
            val completed = e.getValue();
            val element = requirementMap.get(id);
            element.updateProgress(completed);
        }
    }

    public void pin() {
        pinText.setValue(I18N.BEESWARM_QUEST_MENU_UNPIN)
                .setTooltip(I18N.BEESWARM_QUEST_MENU_UNPIN_TOOLTIP);
    }

    public void unpin() {
        pinText.setValue(I18N.BEESWARM_QUEST_MENU_PIN)
                .setTooltip(I18N.BEESWARM_QUEST_MENU_PIN_TOOLTIP);
    }

    public int getRequirementCount() {
        return requirementsLayout.getChildCount();
    }

}
