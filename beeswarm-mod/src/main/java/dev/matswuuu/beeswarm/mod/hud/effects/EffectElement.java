package dev.matswuuu.beeswarm.mod.hud.effects;

import dev.matswuuu.beeswarm.mod.element.TemporalCarved;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.List;

@SuperBuilder
@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectElement extends TemporalCarved<EffectElement> {

    final String texture;
    final Text text;
    final EffectTooltip effectTooltip;

    double duration;
    List<String> localizedNames;
    List<String> characteristics;

    long startTime;
    @Builder.Default
    int amount = 1;

    public EffectElement(EffectElementBuilder<?, ?> builder) {
        this.texture = builder.texture;
        this.localizedNames = builder.localizedNames;
        this.duration = builder.duration;
        this.characteristics = builder.characteristics;
        this.startTime = builder.startTime;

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

        effectTooltip = new EffectTooltip()
                .setStartTime(startTime)
                .setDuration(duration);
        registerEvent(PreRenderEvent.class, event -> {
            setOutlineColor(Palette.RED.progressTo(Palette.GREEN, progress).setAlpha(1));
            if (isHover) effectTooltip.render();
        });
    }

    public EffectElement setAmount(int amount) {
        this.amount = amount;
        text.setValue(amount > 1 ? String.valueOf(amount) : "");
        return this;
    }

    public EffectElement setLocalizedNames(List<String> localizedNames) {
        this.localizedNames = localizedNames;
        effectTooltip.setLocalizedNames(localizedNames);
        return this;
    }

    public EffectElement setCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        effectTooltip.setCharacteristics(characteristics);
        return this;
    }

    public EffectElement setDuration(double duration) {
        this.duration = duration;
        setTime(startTime, (long) (startTime + duration));
        effectTooltip.setStartTime(startTime).setDuration(duration);
        return this;
    }

}
