package dev.matswuuu.beeswarm.mod.element.hud.top;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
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
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.carved.ProgressBar;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Container;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBar extends Container {

    Text honeyText;
    ProgressBar pollenBar;

    @NonFinal
    V3 currentPos = new V3(0, 16);

    @NonFinal
    boolean previousState;
    @NonFinal
    boolean hide;

    public TopBar() {
        honeyText = new Text()
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);
        honeyText.addFormatter(NumberTextFormatter.numberFormatter(honeyText));
        val honeyLayout = new CarvedRectangle()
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

        setPos(currentPos);
        setOriginAndAlign(Relative.TOP);
        addChild(honeyLayout, pollenBar);

        registerEvent(PreRenderEvent.class, event -> {
            honeyLayout.setSizeX(Math.max(142, honeyText.getSize().getX() + 28));
            honeyLayout.setPosX(-honeyLayout.getSize().getX() - 7);
            pollenBar.setPosX(7);
            pollenBar.setSizeX(Math.max(142, textProgressBar.getSize().getX() + 28));
        });
        registerEvent(PreTickEvent.class, event -> {
            val key = Enginex.getGameSettings().getPlayerListShortcutKey();
            val state = Keyboard.isKeyDown(key);

            if (state == previousState) return;
            previousState = state;

            if (!state && hide) {
                hide = false;
                SimpleAnimation.playPosition(
                        this,
                        currentPos,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            } else if (Enginex.getScreen() == null && state && !hide) {
                hide = true;
                SimpleAnimation.playPosition(
                        this,
                        new V3(0, -24),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            }
        });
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
                    val pos = MathUtil.calculateDifference(this.pos, new V3(0, 16), progress);
                    setPos(pos);
                }).onComplete(e -> currentPos = new V3(0, 16));
    }

}
