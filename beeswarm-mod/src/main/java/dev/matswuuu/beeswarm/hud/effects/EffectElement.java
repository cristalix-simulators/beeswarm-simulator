package dev.matswuuu.beeswarm.hud.effects;

import dev.matswuuu.beeswarm.element.OutlinedTemporalCarved;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Mouse;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectElement extends OutlinedTemporalCarved {

    String texture;

    @NonFinal
    Text text;

    public EffectElement(String texture, int amount, long start, long end) {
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

        setTime(start, end);
        setSize(new V3(44, 44));
        setColor(Palette.BLACK.alpha(0.62));
        addChild(image);
    }

    public EffectElement setAmount(int amount) {
        if (amount > 1) text.setValue(String.valueOf(amount));
        return this;
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        secondOutlineColor = Palette.RED.progressTo(Palette.GREEN, progress).setAlpha(1);
        super.render(partialTicks, mouseX, mouseY);
    }

}
