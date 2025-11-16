package dev.matswuuu.beeswarm.hud.bar;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.CommandUtils;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import gg.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.concurrent.TimeUnit;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PhenomenonElement extends Container {

    ProgressBar progressBar;

    public PhenomenonElement(String id, String localizedName, String texture) {
        this.progressBar = new ProgressBar(0, 0, Palette.BLUE_62)
                .setCarveSize(2)
                .setSize(new V3(48, 48))
                .setRotation(new V3(0, 0, -90))
                .setOriginAndAlign(Relative.CENTER);
        progressBar.getTextElement()
                .setValue(texture)
                .setScale(1.8)
                .setPos(new V3(0, 2))
                .setRotation(new V3(0, 0, 90));
        progressBar.registerEvent(ProgressBarUpdateEvent.class, event -> {
            val millis = (long) ((progressBar.getTimerEnd() - progressBar.getTimerStart()) * event.getProgress());
            val timeLeft = TimeFormatter.ofMilliseconds(millis)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get();
            val tooltip = TooltipData.builder()
                    .title(localizedName)
                    .linesArray(
                            I18n.of(I18N.BEESWARM_PHENOMENON_TOOLTIP_TIME_LEFT, timeLeft),
                            I18N.BEESWARM_PHENOMENON_TOOLTIP_DETAILS
                    )
                    .cornerColor(Palette.CYAN_LIGHT)
                    .tooltipChatScreenOnly(true)
                    .build();
            setTooltip(tooltip);
        });

        setId(id);
        setSize(progressBar.getSize());
        addChild(progressBar);

        registerEvent(MouseLeftClickEvent.class, event -> CommandUtils.sendCommand("tutorial"));
    }

    public void setTimer(long start, long end) {
        progressBar.setTimer(start, end);
    }

}
