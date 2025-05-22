package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.utils.ElementUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestElement extends AbstractLayout<QuestElement> {

    Map<String, QuestRequirementElement> requirements;
    Text nameText;
    GridLayout requirementsLayout;

    public QuestElement(String questKey, Collection<QuestRequirementElement> requirements) {
        this.requirements = requirements.stream()
                .collect(Collectors.toMap(QuestRequirementElement::getKey, v -> v));

        val localizedName = String.format(I18NPattern.QUEST_LOCALIZED_NAME_PATTERN, questKey);
        nameText = new Text(localizedName)
                .setAutoSkip(300)
                .setScale(1.24)
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setAlign(Relative.TOP);
        requirementsLayout = new GridLayout(LayoutPriority.VERTICAL, 4, 2, 8, 140)
                .addChild(ElementUtil.collectionToArray(requirements));
        val layout = new VerticalLayout(24)
                .setPosX(14)
                .addChild(nameText, requirementsLayout);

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

}
