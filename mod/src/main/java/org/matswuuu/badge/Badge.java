package org.matswuuu.badge;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.quest.Quest;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends CarvedRectangle {

    ProgressBar progressBar = (ProgressBar) new ProgressBar()
            .setOutline(2)
            .setColor(Palette.GREEN)
            .setSize(new V3(365, 30))
            .setPos(new V3(0, -20))
            .setTooltip("beeswarm.badges.screen.receivereward")
            .setOriginAndAlign(Relative.BOTTOM);
    HorizontalLayout layout = new HorizontalLayout(10)
            .setPos(new V3(20, 20))
            .setOriginAndAlign(Relative.LEFT);
    long[] requirementValues;

    @NonFinal
    int current;
    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public Badge(String name, String localizedName, int current, long[] requirementValues,
                 String buff, double[] buffValues) {
        this.current = current;
        this.requirementValues = requirementValues;

        val badgeNameText = new Text(localizedName)
            .setLineHeight(25)
            .setAutoSkip(280)
            .setScale(new V3(1.15, 1.15))
            .setPos(new V3(20, 20))
            .setOriginAndAlign(Relative.TOP_LEFT);

        val buffText = new Text(buff)
                .setLineHeight(25)
                .setAutoSkip(380)
                .setPos(new V3(20, -30))
                .setOriginAndAlign(Relative.LEFT);

        for (val buffValue : buffValues)
            layout.addChild(createBuffRectangle(buffValue));
        updateColor();

        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());
        progressBar.onHover((e, state) -> progressBar.getBar().setColor(state ?
                ButtonColor.RED.getHoverColor() : ButtonColor.RED.getDefaultColor()));
        progressBar.onLeftClick(e -> {
            Enginex.getCurrentScreen().close();

            e.setInteractive(false);
            next();

            new AdvancedModTransfer()
                    .writeString(name)
                    .send("bss:reward_badge");
        });
        progressBar.setInteractive(false);

        setSize(new V3(405, 200));
        setColor(Palette.BLACK.alpha(0.3));
        addChild(progressBar, badgeNameText, buffText, layout);
    }

    private CarvedRectangle createBuffRectangle(double value) {
        val text = new Text((int) (value * 100) + "%").setOriginAndAlign(Relative.CENTER);

        return new CarvedRectangle()
                .setSize(new V3(65, 30))
                .addChild(text);
    }

    private void updateColor() {
        val children = layout.getChilds();
        val size = children.size();

        for (int i = 0; i < size; i++)
            children.get(i).setColor(current == i ? Palette.GREEN : Palette.RED_LIGHT);
    }

    public void update(double completed) {
        if (state != Quest.State.IN_PROGRESS) return;

        val required = requirementValues[current];
        progressBar.setText(Utils.formatNumber(Math.min(completed, required)) + "/" + Utils.formatNumber(required))
                .setProgress(completed / required);

        if (completed >= required) {
            state = Quest.State.COMPLETED;
            progressBar.setInteractive(true);
        }
    }

    public void next() {
        if (current + 1 == requirementValues.length) {
            state = Quest.State.FINISHED;

            progressBar.setText("beeswarm.quest.screen.done").setProgress(1);
        } else {
            current++;
            updateColor();
            state = Quest.State.IN_PROGRESS;
        }
    }

}
