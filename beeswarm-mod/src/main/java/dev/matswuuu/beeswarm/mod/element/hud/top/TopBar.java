package dev.matswuuu.beeswarm.mod.element.hud.top;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.layout.SizedHorizontalLayout;
import dev.matswuuu.beeswarm.mod.element.layout.SizedVerticalLayout;
import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.service.logger.LoggingService;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.tick.PreRenderEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.text.DecimalFormat;
import java.util.regex.Pattern;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBar extends Container {

    Text honeyText;
    ProgressBar pollenBar;

    @NonFinal
    boolean previousState;
    @NonFinal
    boolean hide;

    public TopBar() {
        val defaultPos = new V3(0, 16);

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

        setPos(defaultPos);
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
                        defaultPos,
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            } else if (Enginex.getScreen() == null && state && !hide) {
                hide = true;
                SimpleAnimation.playPosition(
                        this,
                        new V3(defaultPos.getX(), -24),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            }
        });
    }

}
