package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.element.OutlinedTemporalCarved;
import ru.cristalix.enginex.event.HoverEvent;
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

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectElement extends OutlinedTemporalCarved {

    String texture;
    Text text;

    @NonFinal
    int amount;

    public EffectElement(String texture, String localizedName, int amount,
                         double duration, List<String> characteristics) {
        super(2);
        this.secondOutlineColor = Palette.GREEN;
        this.texture = texture;

        text = new Text()
                .setPos(new V3(8, 8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT);
        setAmount(amount);

        val image = new Image(texture)
                .setSize(new V3(36, 36))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text);

        setTooltip(TooltipData.builder().lines(characteristics).build());
        setDuration(duration);
        setSize(new V3(44, 44));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(image);
        
        val tooltip = new EffectTooltip(localizedName, characteristics, duration);
        registerEvent(HoverEvent.class, event -> {
            if (event.isHover()) tooltip.render();
        });
    }

    public EffectElement setAmount(int amount) {
        this.amount = amount;
        if (amount > 1) text.setValue(String.valueOf(amount));
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        secondOutlineColor = Palette.RED.progressTo(Palette.GREEN, progress).setAlpha(1);
        super.render(partialTicks, mouseX, mouseY);
    }

}
