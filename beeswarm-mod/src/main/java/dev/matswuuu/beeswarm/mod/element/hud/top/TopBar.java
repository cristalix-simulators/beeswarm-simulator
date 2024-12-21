package dev.matswuuu.beeswarm.mod.element.hud.top;

import dev.matswuuu.beeswarm.I18N;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.checkerframework.checker.units.qual.A;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBar extends HorizontalLayout {

    Text honeyText;
    ProgressBar pollenBar;

    @NonFinal
    boolean previousState;
    @NonFinal
    boolean hide;

    public TopBar() {
        val defaultPos = new V3(-2, 16);

        honeyText = new Text()
                .setShadow(true)
                .setOriginAndAlign(Relative.CENTER);
        val honeyRectangle = new CarvedRectangle(2, 2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .setSize(new V3(142, 24))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(honeyText)
                .setTooltip(I18N.BEESWARM_OVERLAY_HONEY);

        pollenBar = new ProgressBar(0, 0, Palette.BLUE_LIGHT.alpha(0.62))
                .setCarveSize(2)
                .setOutline(2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .setSize(new V3(142, 24))
                .setOriginAndAlign(Relative.RIGHT)
                .setTooltip(I18N.BEESWARM_OVERLAY_POLLEN);
        pollenBar.getTextElement().setShadow(true);

        setSpacing(16);
        setPos(defaultPos);
        setOriginAndAlign(Relative.TOP);
        addChild(honeyRectangle, pollenBar);

        registerEvent(PreTickEvent.class, event -> {
            val key = Enginex.getGameSettings().getPlayerListShortcutKey();
            val state = Keyboard.isKeyDown(key);

            if (state == previousState) return;
            previousState = state;

            if (!state && hide) {
                hide = false;
                SimpleAnimation.playPosition(
                        this,
                        defaultPos,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            } else if (Enginex.getScreen() == null && state && !hide) {
                hide = true;
                SimpleAnimation.playPosition(
                        this,
                        new V3(defaultPos.getX(), -getSize().getY()),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            }
        });
    }

}
