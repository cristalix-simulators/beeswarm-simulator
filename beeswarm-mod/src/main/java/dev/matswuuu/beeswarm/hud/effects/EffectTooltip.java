package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.element.AbstractTooltip;
import dev.matswuuu.beeswarm.utils.TimeFormatter;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

public class EffectTooltip extends AbstractTooltip {

    public EffectTooltip(String localizedName, List<String> characteristics,
                         long startTime, double duration) {
        val formattedLocalizedName = Enginex.getClientApi().languageManager()
                .getCurrentLocale().formatMessage(localizedName).toUpperCase();

        val nameText = new Text("§l" + formattedLocalizedName)
                .setScale(1.24)
                .setPos(new V3(14, 14))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val nameCarved = new CarvedRectangle()
                .setColor(Palette.GREY_MIDDLE)
                .setOriginAndAlign(Relative.TOP)
                .addChild(nameText);

        val hasCharacteristics = !characteristics.isEmpty();
        val characteristicsLayout = new VerticalLayout(8)
                .setPos(new V3(0, 8))
                .setEnabled(hasCharacteristics);
        for (var s : characteristics) {
            val text = new Text(s).setScale(1.16);
            characteristicsLayout.addChild(text);
        }

        val timeLeftText = new Text().setAutoSkip(290);
        timeLeftText.registerEvent(PreTickEvent.class, event -> {
            val timeLeft = startTime + duration - System.currentTimeMillis();
            if (timeLeft <= 0) PostOverlay.get().removeChild(this);

            val stringTimeLeft = TimeFormatter.ofMilliseconds((long) timeLeft)
                    .with(TimeFormatter.TimeField.HOUR)
                    .with(TimeFormatter.TimeField.MINUTE)
                    .with(TimeFormatter.TimeField.SECOND)
                    .get("\uE0C4 §7");
            timeLeftText.setValue(stringTimeLeft);
        });

        if (hasCharacteristics) timeLeftText.setPos(new V3(0, 20));

        val layout = new VerticalLayout(8)
                .setPos(new V3(14, 58))
                .addChild(characteristicsLayout, timeLeftText);

        setRenderState(RenderState.OVERLAY);
        setShadowSize(36);
        setColor(Palette.GREY_DARK);
        setEnabled(false);
        addChild(nameCarved, layout);
        PostOverlay.add(this);

        var x = (nameText.getSize().getX() + 14) * 1.24;
        x = Math.max((layout.getSize().getX() + 14) * 1.16, x);
        x += 14;

        timeLeftText.setAutoSkip(x - 28);
        nameCarved.setSize(new V3(x, 48));
        setSize(new V3(x, 48 + 10 + layout.getSize().getY() +
                18 + (hasCharacteristics ? 18 : 0) ));
    }


}
