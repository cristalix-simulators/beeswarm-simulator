package org.matswuuu.screens.badges;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Cursor;
import org.lwjgl.input.Mouse;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.List;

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

    public BadgeElement(String name, String localizedName, String statLocalizedName, List<Double> values,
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
        for (val value : values)
            layout.addChild(createBuffRectangle(value));

        progressBar.onLeftClick(e -> {
            e.setInteractive(false);

            new ModTransfer()
                    .writeString(name)
                    .send("bss:reward_badge");
        });

        addChild(progressBar, badgeNameText, statNameText, layout);
    }

    private AbstractElement createBuffRectangle(double value) {
        val text = new Text(String.valueOf(value))
                .setOriginAndAlign(Relative.CENTER);

        return new CarvedRectangle(5, 0)
                .setSize(new V3(40, 30))
                .setColor(Palette.BLUE_LIGHT)
                .addChild(text);
    }

    public void finish() {
        progressBar.setInteractive(true);
        progressBar.onHover((e, state) -> progressBar.getBar().setColor(state ?
                ButtonColor.RED.getHoverColor() : ButtonColor.RED.getDefaultColor()));
    }

    public void complete() {
        progressBar.setText("Завершен");
        progressBar.setProgress(100);
    }

    public void update(double completed) {
        progressBar.setText(Utils.format(completed) + "/" + Utils.format(required));
        progressBar.setProgress(completed / required);

        if (completed == required) finish();
    }
}
