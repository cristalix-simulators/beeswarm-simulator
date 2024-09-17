package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.element.CarvedRectangleBuilder;
import dev.matswuuu.beeswarm.element.OutlinedTemporalCarved;
import dev.matswuuu.beeswarm.element.TemporalCarved;
import lombok.Builder;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.renderer.TooltipData;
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
    String localizedName;
    double duration;
    List<String> characteristics;

    Text text;

    @NonFinal
    long startTime;
    @NonFinal
    int amount;

    public EffectElement(EffectElementBuilder<?, ?> builder) {
        this.texture = builder.texture;
        this.localizedName = builder.localizedName;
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

        val tooltip = new EffectTooltip(localizedName, characteristics, startTime, duration);
        registerEvent(PreRenderEvent.class, event -> {
            setOutlineColor(Palette.RED.progressTo(Palette.GREEN, progress).setAlpha(1));
            if (isHover) tooltip.render();
        });
    }

    public EffectElement setAmount(int amount) {
        this.amount = amount;
        if (amount > 1) text.setValue(String.valueOf(amount));
        return this;
    }

}
