package org.matswuuu.screens.badges;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BadgeElement extends CarvedRectangle {
    final ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setColor(Palette.GREEN_LIGHT)
            .setSize(new V3(380, 30))
            .setPos(new V3(0, -15))
            .setOriginAndAlign(Relative.BOTTOM);
    final double required;

    @Setter
    double completed;
    boolean ended;

    public BadgeElement(String name, String localizedName, String statLocalizedName, Map<Double, Boolean> values,
                        double required, double completed) {
        super(5, 0);
        this.completed = completed;
        this.required = required;

        setSize(new V3(400, 150));
        setColor(Palette.BLACK.alpha(0.62));
        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());

        update(completed);

        val badgeNameText = new Text(localizedName)
                .setLineHeight(24.0)
                .setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val statNameText = new Text(statLocalizedName)
                .setLineHeight(24.0)
                .setPos(new V3(-20, 0))
                .setOriginAndAlign(Relative.RIGHT);

        val layout = new HorizontalLayout(10)
                .setPos(new V3(10, 50))
                .setOriginAndAlign(Relative.TOP_LEFT);
        for (val e : values.entrySet())
            layout.addChild(createBuffRectangle(e.getKey(), e.getValue()));

        progressBar.onLeftClick(e -> {
            e.setInteractive(false);

            new ModTransfer()
                    .writeString(name)
                    .send("bss:reward_badge");
        });
        progressBar.setInteractive(false);

        addChild(progressBar, badgeNameText, statNameText, layout);
    }

    private AbstractElement createBuffRectangle(double value, boolean current) {
        val text = new Text(String.valueOf(value))
                .setOriginAndAlign(Relative.CENTER);

        return new CarvedRectangle(5, 1)
                .setSize(new V3(40, 30))
                .setColor(current ? Palette.GREEN_LIGHT : Palette.BLUE_LIGHT)
                .addChild(text);
    }

    public void finish() {
        progressBar.setInteractive(true);
        progressBar.onHover((e, state) -> progressBar.getBar().setColor(state ?
                ButtonColor.RED.getHoverColor() : ButtonColor.RED.getDefaultColor()));
    }

    public void end() {
        ended = true;

        progressBar.setText("Завершен").setProgress(1);
    }

    public void update(double completed) {
        if (ended) return;

        progressBar.setText(Utils.format(completed) + "/" + Utils.format(required));
        progressBar.setProgress(completed / required);

        if (completed == required) finish();
    }
}
