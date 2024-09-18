package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.element.TemporalCarved;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectElement extends TemporalCarved {

    String texture;
    double duration;

    Text text;
    EffectTooltip tooltip;

    @NonFinal
    List<String> localizedNames;
    @NonFinal
    List<String> characteristics;

    @NonFinal
    long startTime;
    @NonFinal
    int amount;

    public EffectElement(EffectElementBuilder<?, ?> builder) {
        this.texture = builder.texture;
        this.localizedNames = builder.localizedNames;
        this.duration = builder.duration;
        this.characteristics = builder.characteristics;
        this.startTime = builder.startTime;
        this.amount = builder.amount;

        text = new Text()
                .setPos(new V3(8, 8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setInteractive(false);
        setAmount(amount);

        val image = new Image(texture)
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text)
                .setInteractive(false);

        setTime(startTime, (long) (startTime + duration));
        setCarveSize(2);
        setSize(new V3(44, 44));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(image);
        setInteractive(true);

        tooltip = new EffectTooltip(duration)
                .setStartTime(startTime)
                .setLocalizedNames(localizedNames)
                .setCharacteristics(characteristics);
        registerEvent(PreRenderEvent.class, event -> {
            setOutlineColor(Palette.RED.progressTo(Palette.GREEN, progress).setAlpha(1));
            if (isHover) tooltip.render();
        });
    }

    public EffectElement setAmount(int amount) {
        this.amount = amount;
        text.setValue(amount > 1 ? String.valueOf(amount) : "");
        return this;
    }

    public EffectElement setLocalizedNames(List<String> localizedNames) {
        this.localizedNames = localizedNames;
        tooltip.setLocalizedNames(localizedNames);
        return this;
    }

    public EffectElement setCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        tooltip.setCharacteristics(characteristics);
        return this;
    }

    public EffectElement setStartTime(long startTime) {
        this.startTime = startTime;
        tooltip.setStartTime(startTime);
        return this;
    }

}
