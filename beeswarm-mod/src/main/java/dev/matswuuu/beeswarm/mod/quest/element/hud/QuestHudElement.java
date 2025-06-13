package dev.matswuuu.beeswarm.mod.quest.element.hud;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.quest.element.screen.QuestRequirementElement;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import lombok.val;

import java.util.List;

public class QuestHudElement extends VerticalLayout {

    public QuestHudElement(String questKey, List<QuestRequirementElement> requirements) {
        val title = String.format(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN, questKey);
        val titleText = new Text(title);

        addChild(titleText);
    }

}
