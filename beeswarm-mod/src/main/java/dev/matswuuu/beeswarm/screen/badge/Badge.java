package dev.matswuuu.beeswarm.screen.badge;

import dev.matswuuu.beeswarm.screen.quest.Quest;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.*;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends CarvedRectangle {

    String name;
    String localizedName;
    List<Long> requirementValues;
    String buff;
    List<Double> buffValues;

    ProgressBar progressBar = new ProgressBar();
    HorizontalLayout layout = new HorizontalLayout(10);

    @NonFinal
    int current;
    @NonFinal
    Quest.State state = Quest.State.IN_PROGRESS;

    public Badge(String name, String localizedName, int current,
                 List<Long> requirementValues, String buff, List<Double> buffValues) {
        this.name = name;
        this.localizedName = localizedName;
        this.current = current;
        this.requirementValues = requirementValues;
        this.buff = buff;
        this.buffValues = buffValues;

        progressBar.setOutline(2)
                .setColor(Palette.GREEN)
                .setSize(new V3(365, 30))
                .setPos(new V3(0, -20))
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.getBar().setColor(ButtonColor.RED.getDefaultColor());
        progressBar.registerEvent(HoverEvent.class, event ->
                progressBar.getBar().setColor(event.isHover() ?
                        ButtonColor.RED.getHoverColor() : ButtonColor.RED.getDefaultColor())
        );
        progressBar.registerEvent(MouseLeftClickEvent.class, event -> {
            Enginex.getCurrentScreen().close();

            event.getElement().setInteractive(false);
            next();

            ModTransferManager.get().send("bss:reward_badge", name);
        });

        layout.setPos(new V3(20, 20))
                .setOriginAndAlign(Relative.LEFT);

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

        setSize(new V3(405, 200));
        setColor(Palette.BLACK.alpha(0.3));
        addChild(progressBar, badgeNameText, buffText, layout);
    }

    private CarvedRectangle createBuffRectangle(double value) {
        val text = new Text((int) (value * 100) + "%")
                .setOriginAndAlign(Relative.CENTER);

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

        val required = requirementValues.get(current);
        progressBar.setText(Utils.formatNumber(Math.min(completed, required)) + "/" + Utils.formatNumber(required))
                .setProgress(completed / required);

        if (completed >= required) {
            state = Quest.State.COMPLETED;
            progressBar.setTooltip("beeswarm.badges.screen.receivereward");
        }
    }

    public void next() {
        if (current + 1 == requirementValues.size()) {
            state = Quest.State.FINISHED;
            progressBar.setText("beeswarm.quest.screen.done").setProgress(1);
        } else {
            current++;
            updateColor();
            state = Quest.State.IN_PROGRESS;
            progressBar.setInteractive(false).setTooltip((String) null);
        }
    }

}
