package org.matswuuu.screens.quests;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Palette;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Requirement {
    @Getter
    ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setColor(Palette.GREEN_LIGHT)
            .setSize(new V3(300, 30))
            .setPos(new V3(0, -15))
            .setOriginAndAlign(Relative.BOTTOM);
    String textRequirement;
    double required;

    @NonFinal
    boolean finished;

    public Requirement(String textRequirement, double required, double completed) {
        this.textRequirement = textRequirement;
        this.required = required;

        update(completed);
        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());
    }

    public void update(double completed) {
        if (finished) return;

        progressBar
                .setProgress(completed / required)
                .setText(textRequirement + "\n" + completed + "/" + required);

        if (completed == required) finish();
    }

    public void finish() {
        finished = true;
        progressBar.setText("Завершен").setProgress(1);
    }
}
