package dev.matswuuu.beeswarm.quest.element.screen;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.util.Palette2;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.carved.ProgressBar;
import lombok.val;
import lombok.var;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestRequirementElement extends AbstractLayout<QuestRequirementElement> {

    QuestData.Requirement requirementData;

    Text requirementText;
    Text completionText;
    ProgressBar progressBar;

    public QuestRequirementElement(QuestData.Requirement requirementData) {
        this.requirementData = requirementData;

        val key = requirementData.getKey();
        val requirement = requirementData.getRequirement();
        val required = requirementData.getRequired();

        val localizedName = requirement.getLocalizedName(key);
        var template = requirement.getQuestTemplate();
        template = requirement == QuestRequirement.RAISE_BEE_LEVEL ?
                 template + (required == 1 ? 1 : 2) : template;
        val i18n = I18n.of(template, required, localizedName);

        requirementText = new Text(i18n);
        requirementText.setAutoSkip(422)
                .setPos(new V3(14, -54))
                .setColor(Palette.GREY_DARK_86)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addFormatter(NumberTextFormatter.numberFormatter(requirementText));

        completionText = new Text();
        completionText.setPos(new V3(0, 24))
                .setColor(Palette.GREY_DARK_86)
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addFormatter(NumberTextFormatter.numberFormatter(completionText));

        progressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(422, 10))
                .setPos(new V3(0, -36))
                .setOriginAndAlign(Relative.BOTTOM)
                .addChild(completionText);
        progressBar.getBar()
                .setSizeY(12)
                .setColor(Palette.GREEN);

        setOutline(2);
        setColor(Palette.WHITE_0);
        setOutlineColor(Palette2.BROWN_MIDDLE.alpha(0.62));
        addChild(requirementText, progressBar);
    }

    @Override
    protected void rescale() {
        setSize(new V3(446, 24 + 36 + requirementText.getSize().getY() + progressBar.getSize().getY()));
    }

    public void updateProgress(double completed) {
        val required = requirementData.getRequired();
        progressBar.setProgress(completed / required);
        completionText.setValue(String.format("num(%s)/num(%s)", completed, required));
    }

}
