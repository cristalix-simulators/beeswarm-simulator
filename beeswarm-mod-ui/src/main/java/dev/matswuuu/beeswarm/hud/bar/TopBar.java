package dev.matswuuu.beeswarm.hud.bar;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.i18n.I18n;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.lwjgl.input.Keyboard;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;

@EqualsAndHashCode(callSuper = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TopBar extends Container {

    final Text honeyText;
    final ProgressBar pollenBar;

    V3 currentPos = new V3(0, 16);

    double pollen;
    double honey;
    double capacity = 1;

    double lastHoney = -1;
    double lastPollen = -1;

    long nextUpdate;

    public TopBar() {
        honeyText = NumberTextFormatter.newText()
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);
        val honeyCarved = new CarvedRectangle()
                .setSizeY(24)
                .setCarveSize(2)
                .setOutline(2)
                .setColor(Palette.BLACK_62)
                .addChild(honeyText);

        pollenBar = new ProgressBar()
                .setCarveSize(2)
                .setOutline(2)
                .setSizeY(24)
                .setColor(Palette.BLACK_62)
                .setTooltip(I18N.BEESWARM_OVERLAY_POLLEN, true);
        val textProgressBar = pollenBar.getTextElement();
        textProgressBar.setShadow(true)
                .addFormatter(NumberTextFormatter.numberFormatter(textProgressBar));

        setSize(new V3(0, 24));
        setPos(currentPos);
        addChild(honeyCarved, pollenBar);

        Enginex.getTimerManager().every(3, self -> {
            lastHoney = honey;
            lastPollen = pollen;
        });

        registerEvent(PreRenderEvent.class, event -> {
            honeyCarved.setSizeX(Math.max(142, honeyText.getSize().getX() + 28));
            honeyCarved.setPosX(-honeyCarved.getSize().getX() - 7);
            pollenBar.setPosX(7);
            pollenBar.setSizeX(Math.max(142, textProgressBar.getSize().getX() + 28));
        });
        registerEvent(PreTickEvent.class, event -> {
            updateHoney();
            updatePollen();
        });
    }

    private double getPerSecond(double last, double current) {
        if (last == -1) return 0;

        val now = System.currentTimeMillis();
        if (nextUpdate > now) return current - last;
        if (current > last) {
            nextUpdate = now + 2_000;
            return current - last;
        }

        return 0;
    }

    private void updateHoney() {
        val perSecond = getPerSecond(lastHoney, honey);
        val text = perSecond > 0 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY_PER_SECOND, honey, perSecond) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_HONEY, honey);
        honeyText.setValue(text);
    }

    private void updatePollen() {
        val perSecond = getPerSecond(lastPollen, pollen);
        val text = perSecond > 0 ?
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN_PER_SECOND, pollen, capacity, pollen - lastPollen) :
                I18n.of(I18N.BEESWARM_OVERLAY_TOP_BAR_POLLEN, pollen, capacity);
        pollenBar.setProgress(pollen / capacity)
                .setText(text);
        pollenBar.getBar().setColor(pollen >= capacity ? Palette.RED_LIGHT_62 : Palette.BLUE_LIGHT_62);;
    }

    public void move(AdvancedByteBuf data) {
        data.readByte();
        val messageText = data.readString();
        val duration = data.readDouble();

        val message = new Text(messageText)
                .setShadow(true)
                .setScale(2)
                .setOriginAndAlign(Relative.CENTER);
        val sizeY = message.getSize().getY() * message.getScale().getY() + 12 + 14;
        currentPos = new V3(0, sizeY);

        SimpleAnimation.playPosition(
                this,
                new V3(0, sizeY),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        ).playAfter(this, "wait", duration, (e, p) -> {})
                .playAfter(this, "back", Animation.DEFAULT_ANIMATION_SPEED, Animation.DEFAULT_OUT_ANIMATION, (e, progress) -> {
                    val pos = MathUtil.lerp(this.pos, new V3(0, 16), progress);
                    setPos(pos);
                }).onComplete(e -> currentPos = new V3(0, 16));
    }

}
