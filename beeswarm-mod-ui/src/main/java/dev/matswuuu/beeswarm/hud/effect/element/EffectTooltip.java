package dev.matswuuu.beeswarm.hud.effect.element;

import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.beeswarm.util.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import gg.cristalix.enginex.render.tooltip.AbstractTooltip;
import gg.cristalix.enginex.util.TextUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.util.List;
import java.util.stream.Collectors;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectTooltip extends AbstractTooltip<VerticalLayout> {

    Text nameText;
    CarvedRectangle nameCarved;
    VerticalLayout characteristicsLayout;
    Text timeLeftText;

    VerticalLayout mainLayout;

    @NonFinal
    long startTime;
    @NonFinal
    double duration;

    public EffectTooltip() {
        super(new VerticalLayout());
        nameText = new Text()
                .setUpperCase(true)
                .setBold(true)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_MIDDLE)
                .addChild(nameText);

        characteristicsLayout = new VerticalLayout()
                .setSpacing(8);
        timeLeftText = new Text()
                .setAutoSkip(290);

        mainLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(characteristicsLayout, timeLeftText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameCarved, mainLayout);

        registerEvents();
    }

    private void registerEvents() {
        timeLeftText.registerEvent(PreTickEvent.class, event -> {
            if (startTime == 0) return;

            var timeLeft = startTime + duration - TimeUtil.millis();
            timeLeft = timeLeft <= 1_000 ? 1_000 : timeLeft;

            val stringTimeLeft = TimeFormatter.ofMilliseconds((long) timeLeft)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get("\uE0C4 §7");
            timeLeftText.setValue(stringTimeLeft);
        });
    }

    private void resize() {
        val x = Math.max(nameText.getSize().getX(), mainLayout.getSize().getX());
        nameCarved.setSize(new V3(x + 28, nameText.getSize().getY() + 28));
        timeLeftText.setAutoSkip(x - 28);
    }

    public EffectTooltip setLocalizedNames(List<String> localizedNames) {
        val formattedNames = localizedNames.stream()
                .map(TextUtil::getLocalizedText)
                .collect(Collectors.joining(",\n"));
        nameText.setValue(formattedNames);
        resize();
        return this;
    }

    public EffectTooltip setCharacteristics(List<String> characteristics) {
        characteristicsLayout.clearChildren();
        for (val s : characteristics) {
            val text = NumberTextFormatter.newText(s);
            characteristicsLayout.addChild(text);
        }
        resize();
        return this;
    }

}
