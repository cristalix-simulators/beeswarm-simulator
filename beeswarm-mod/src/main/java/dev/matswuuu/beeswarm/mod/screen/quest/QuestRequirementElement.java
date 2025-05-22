package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.beeswarm.quest.data.QuestRequirement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.carved.ProgressBar;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestRequirementElement extends AbstractLayout<QuestRequirementElement> {

    Text requirementText;
    Text completionText;
    ProgressBar progressBar;

    @Getter
    String key;
    long required;

    public QuestRequirementElement(QuestRequirement requirement, String key, long required) {
        this.required = required;
        this.key = key;

        requirementText = new Text(requirement.applyTemplate(key, required));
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

    public void setCompleted(double completed) {
        completionText.setValue(String.format("num(%s)/num(%s)", completed, required));
        progressBar.setProgressInstant(completed / required);
    }

    @Override
    protected void rescale() {
        setSize(new V3(446, 24 + 36 + requirementText.getSize().getY() + progressBar.getSize().getY()));
    }

}
