package org.matswuuu.badges;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

import java.util.ArrayList;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BadgeElement extends CarvedRectangle {

    ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setOutline(2)
            .setColor(Palette.GREEN)
            .setSize(new V3(365, 30))
            .setPos(new V3(0, -20))
            .setOriginAndAlign(Relative.BOTTOM);
    double required;
    double completed;
    String buff;
    double[] buffValues;

    @NonFinal
    int currentIndex;
    @NonFinal
    boolean ended;

    public BadgeElement(String name, String localizedName, double required,
                        double completed, String buff, double[] buffValues,
                        int currentIndex) {
        super(5, 2);
        this.completed = completed;
        this.required = required;
        this.buff = buff;
        this.buffValues = buffValues;
        this.currentIndex = currentIndex;

        setSize(new V3(405, 200));
        setColor(Palette.BLACK.alpha(0.3));
        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());

        update(completed);

        val badgeNameText = new Text(localizedName)
                .setLineHeight(25)
                .setScale(new V3(1.3, 1.3))
                .setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.TOP_LEFT);

        val statNameText = new Text(buff)
                .setLineHeight(25)
                .setPos(new V3(-20, -30))
                .setOriginAndAlign(Relative.LEFT);

        val layout = new HorizontalLayout(10)
                .setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.LEFT);

        val length = buffValues.length;
        for (int i = 0; i < length; i++)
            layout.addChild(createBuffRectangle(buffValues[i], currentIndex == i));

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

        return new CarvedRectangle(3, 2)
                .setSize(new V3(65, 30))
                .setColor(current ? Palette.GREEN : Palette.RED_LIGHT)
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

        progressBar.setText(Utils.format(completed) + "/" + Utils.format(required))
                .setProgress(completed / required);

        if (completed == required) finish();
    }
}
