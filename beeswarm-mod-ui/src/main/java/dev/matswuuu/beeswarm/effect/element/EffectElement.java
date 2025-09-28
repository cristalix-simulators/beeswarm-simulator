package dev.matswuuu.beeswarm.effect.element;

import dev.matswuuu.sprukkit.mod.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.render.context.type.PostOverlay;
import gg.cristalix.enginex.render.tooltip.custom.CustomTooltip;
import gg.cristalix.enginex.render.util.GLUtils;
import lombok.*;
import lombok.experimental.Accessors;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.math.V3;

import java.util.List;

@Accessors(chain = true)
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectElement extends CarvedRectangle {

    final Text text;
    final EffectTooltip effectTooltip;

    long start;
    long end;
    double progress = 1;
    
    Color secondOutlineColor = Palette.WHITE;

    double duration;
    int amount;

    public EffectElement(String texture) {
        this.amount = 1;

        text = new Text()
                .setPos(new V3(8, 8))
                .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                .setInteractive(false);
        setAmount(amount);

        val image = new Image()
                .setSize(new V3(32, 32))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text)
                .setInteractive(false);
        ImageUtil.setTexture(image, texture);

        setCarveSize(2);
        setSize(new V3(44, 44));
        setColor(Palette.BLACK_62);
        addChild(image);
        setInteractive(true);

        effectTooltip = new EffectTooltip();
        PostOverlay.add(effectTooltip.getElement());

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(PreRenderEvent.class, event -> {
            val outlineColor = Palette.RED.progressTo(Palette.GREEN, progress);
            setOutlineColor(outlineColor.setAlpha(1));
            if (isHover && Enginex.getGameSettings().isChatScreenOpened()) {
                effectTooltip.updateTooltipPosition(GLUtils.getMousePos());
            }
        });
    }

    public EffectElement setAmount(int amount) {
        this.amount = amount;
        text.setValue(amount > 1 ? String.valueOf(amount) : "");
        return this;
    }

    public EffectElement setLocalizedNames(List<String> localizedNames) {
        effectTooltip.setLocalizedNames(localizedNames);
        return this;
    }

    public EffectElement setCharacteristics(List<String> characteristics) {
        effectTooltip.setCharacteristics(characteristics);
        return this;
    }

    public EffectElement setStart(long start) {
        this.start = start;
        updateTime();
        return this;
    }

    public EffectElement setDuration(double duration) {
        this.duration = duration;
        updateTime();
        return this;
    }

    public void updateTime() {
        this.end = (long) (start + duration);
        this.progress = 1;
        effectTooltip.setStartTime(start)
                .setDuration(duration);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
        super.render(partialTicks, mouseX, mouseY);
        val current = System.currentTimeMillis();
        val dif1 = end - start;
        val dif2 = end - (double) current;
        val needProgress = Math.min(Math.max(dif2 / dif1, 0), 1);
        progress = MathUtil.lerp(progress, needProgress, 0.45 * partialTicks);
    }

}
