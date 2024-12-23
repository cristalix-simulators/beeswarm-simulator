package dev.matswuuu.beeswarm.mod.screen.quest;

import dev.matswuuu.beeswarm.mod.utils.Palette2;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestRequirement extends Mask {

    Text completionText;
    ProgressBar progressBar;

    @Getter
    String key;
    long required;

    public QuestRequirement(String key, long required, String requirement) {
        this.required = required;
        this.key = key;

        val requirementText = new Text(requirement)
                .setAutoSkip(422)
                .setPos(new V3(14, -54))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        completionText = new Text()
                .setPos(new V3(0, 24))
                .setColor(Palette.GREY_DARK.alpha(0.86))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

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
        setOutlineColor(Palette2.BROWN_LIGHT.alpha(0.62));
        setSize(new V3(446, 24 + 36 + requirementText.getSize().getY() + progressBar.getSize().getY()));
        addChild(requirementText, progressBar);
    }

    public void setCompleted(double completed) {
        completionText.setValue(String.format("%s/%s",
                NumberFormatter.formatNumber(completed),
                NumberFormatter.formatNumber(required))
        );
        progressBar.setProgress(completed / required);
    }

}
