package dev.matswuuu.beeswarm.quest.element.hud;

import dev.matswuuu.beeswarm.data.quest.QuestData;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestHudRequirementElement extends VerticalLayout {

    QuestData.Requirement requirementData;

    ProgressBar progressBar;
    Text completionText;

    public QuestHudRequirementElement(QuestData.Requirement requirementData) {
        this.requirementData = requirementData;

        val key = requirementData.getKey();
        val requirement = requirementData.getRequirement();
        val required = requirementData.getRequired();

        val localizedName = requirement.getLocalizedName(key);
        var template = requirement.getQuestTemplate();
        template = requirement == QuestRequirement.RAISE_BEE_LEVEL ?
                template + (required == 1 ? 1 : 2) : template;
        val i18n = I18n.of(template, required, localizedName);

        val requirementText = NumberTextFormatter.newText(i18n)
                .setAutoSkip(280);
        this.completionText = NumberTextFormatter.newText()
                .setAutoSkip(280);

        this.progressBar = new ProgressBar()
                .setCarveSize(2)
                .setSize(new V3(280, 8))
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.getBar()
                .setSizeY(10)
                .setColor(Palette.GREEN);

        setSpacing(10);
        addChild(requirementText, progressBar, completionText);
    }

    public void updateProgress(double completed) {
        val required = requirementData.getRequired();
        progressBar.setProgress(completed / required);
        completionText.setValue(String.format("num(%s)/num(%s)", completed, required));
    }

}
