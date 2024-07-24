package dev.matswuuu.beeswarm.screen.quest;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class QuestElement extends Container {

    ProgressBar progressBar;
    double required;

    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public QuestElement(double required, String requirement) {
        this.required = required;

        progressBar = new ProgressBar()
                .setOutline(2)
                .setColor(Palette.GREEN)
                .setSize(new V3(365, 30))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());

        val text = new Text(requirement)
                .setAutoSkip(365)
                .setPos(new V3(0, 20))
                .setOriginAndAlign(Relative.TOP);

        setSize(new V3(365, 120));
        setColor(Palette.BLACK.alpha(0.3));
        addChild(progressBar, text);
    }

    public void update(double completed) {
        if (state != Quest.State.IN_PROGRESS) return;

        progressBar.setText(Utils.formatNumber(completed) + "/" + Utils.formatNumber(required))
                .setProgress(completed / required);

        if (completed >= required) {
            state = Quest.State.COMPLETED;
            progressBar.setText("beeswarm.quest.screen.done");
        }
    }

}
