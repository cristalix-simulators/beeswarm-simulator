package dev.matswuuu.beeswarm.effect.element;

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
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.render.context.type.PostOverlay;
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
    CarvedRectangle nameContainer;
    VerticalLayout characteristicsLayout;
    Text timeLeftText;

    @NonFinal
    long startTime;
    @NonFinal
    double duration;

    public EffectTooltip() {
        super(new VerticalLayout());
        nameText = new Text()
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        nameContainer = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setColor(Palette.GREY_MIDDLE)
                .addChild(nameText);

        characteristicsLayout = new VerticalLayout()
                .setSpacing(8);
        timeLeftText = new Text()
                .setAutoSkip(290);

        val mainLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .addChild(characteristicsLayout, timeLeftText);

        element.setShadowSize(36)
                .setColor(Palette.GREY_DARK)
                .setEnabled(false)
                .addChild(nameContainer, mainLayout);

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
        val hasCharacteristics = characteristicsLayout.getChildCount() != 0;

//        val layout = element.getElementById("main-layout");
        val layout = element;
        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;

        val nameCarvedY = 28 + nameText.getLines().length * 24;
        nameContainer.setSize(new V3(x, nameCarvedY));
//        element.getElementById("main-layout").setPos(new V3(14, 10 + nameCarvedY));

        element.setSize(new V3(x, nameCarvedY + 10 + layout.getSize().getY() +
                18 + (hasCharacteristics ? 18 : 0)));

        timeLeftText.setAutoSkip(x - 28);
    }

    public EffectTooltip setLocalizedNames(List<String> localizedNames) {
        val formattedNames = localizedNames.stream()
                .map(v -> "§l" + TextUtil.getLocalizedText(v).toUpperCase())
                .collect(Collectors.joining(",\n"));
        nameText.setValue(formattedNames);
        resize();
        return this;
    }

    public EffectTooltip setCharacteristics(List<String> characteristics) {
        characteristicsLayout.clearChildren();
        for (val s : characteristics) {
            val text = new Text(s).setScale(1.16);
            characteristicsLayout.addChild(text);
        }
        resize();
        return this;
    }

}
