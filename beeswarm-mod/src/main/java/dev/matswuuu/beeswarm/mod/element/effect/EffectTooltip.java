package dev.matswuuu.beeswarm.mod.element.effect;

import dev.matswuuu.beeswarm.mod.element.AbstractTooltip;
import dev.matswuuu.beeswarm.mod.utils.TimeFormatter;
import dev.matswuuu.beeswarm.util.TimeUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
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
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectTooltip extends AbstractTooltip {

    long startTime;
    double duration;

    public EffectTooltip() {
        val nameText = new Text()
                .setId("name-text")
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nameCarved = new CarvedRectangle()
                .setCarveCorners(true, true, false, false)
                .setId("name-carved")
                .setColor(Palette.GREY_MIDDLE)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        val characteristicsLayout = new VerticalLayout(8)
                .setId("characteristics-layout")
                .setPos(new V3(0, 8));

        val timeLeftText = new Text()
                .setId("time-left-text")
                .setAutoSkip(290);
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

        val layout = new VerticalLayout(8)
                .setId("main-layout")
                .setPos(new V3(14, 58))
                .addChild(characteristicsLayout, timeLeftText);

        setRenderState(RenderState.ALWAYS);
        setShadowSize(36);
        setColor(Palette.GREY_DARK);
        setEnabled(false);
        addChild(nameCarved, layout);
        PostOverlay.add(this);
    }

    private void resize() {
        val characteristicsLayout = getElementById("characteristics-layout");
        val hasCharacteristics = characteristicsLayout.getChildCount() != 0;

        val nameText = getElementById("name-text", Text.class);
        val layout = getElementById("main-layout");
        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;

        val nameCarvedY = 28 + nameText.getLines().length * 24;
        getElementById("name-carved").setSize(new V3(x, nameCarvedY));
        getElementById("main-layout").setPos(new V3(14, 10 + nameCarvedY));

        setSize(new V3(x, nameCarvedY + 10 + layout.getSize().getY() +
                18 + (hasCharacteristics ? 18 : 0)));

        getElementById("time-left-text", Text.class).setAutoSkip(x - 28);
    }

    private String formatLocalizedName(String localizedName) {
        return "§l" + Enginex.getClientApi().languageManager()
                .getCurrentLocale().formatMessage(localizedName).toUpperCase();
    }

    public EffectTooltip setLocalizedNames(List<String> localizedNames) {
        val formattedNames = localizedNames.stream()
                .map(this::formatLocalizedName)
                .collect(Collectors.joining(",\n"));
        getElementById("name-text", Text.class).setValue(formattedNames);
        resize();

        return this;
    }

    public EffectTooltip setCharacteristics(List<String> characteristics) {
        val characteristicsLayout = getElementById("characteristics-layout");
        characteristicsLayout.clearChildren();
        for (val s : characteristics) {
            val text = new Text(s).setScale(1.16);
            characteristicsLayout.addChild(text);
        }

        getElementById("time-left-text")
                .setPos(new V3(0, !characteristics.isEmpty() ? 20 : 0));
        resize();

        return this;
    }

}
