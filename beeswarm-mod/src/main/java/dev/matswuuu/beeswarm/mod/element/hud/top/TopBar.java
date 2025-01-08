package dev.matswuuu.beeswarm.mod.element.hud.top;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.progressbar.NumericProgressBar;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TopBar extends HorizontalLayout {

    Text honeyText;
    NumericProgressBar pollenBar;

    @NonFinal
    boolean previousState;
    @NonFinal
    boolean hide;

    @NonFinal
    boolean wasCategoryOpened;

    public TopBar() {
        val defaultPos = new V3(-2, 16);

        honeyText = new NumericText()
                .setOriginAndAlign(Relative.CENTER);
        val honeyBlock = new HorizontalLayout(){
            @Override
            public void rescale() {
                setSizeX(Math.max(142, honeyText.getSize().getX() + 24));
            }
        };
        honeyBlock.setCarveSize(2)
                .setOutline(2)
                .setSizeY(24)
                .setColor(Palette.BLACK.alpha(0.62))
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .setOriginAndAlign(Relative.LEFT)
                .addChild(honeyText)
                .setTooltip(I18N.BEESWARM_OVERLAY_HONEY);

        pollenBar = new NumericProgressBar(0, 0, Palette.BLUE_LIGHT.alpha(0.62)){
            @Override
            public void rescale() {
                if (textElement != null) {
                    setSizeX(Math.max(142, textElement.getSize().getX() + 24));
                    super.rescale();
                }
            }
        };
        pollenBar.setCarveSize(2)
                .setOutline(2)
                .setColor(Palette.BLACK.alpha(0.62))
                .setOutlineColor(Palette.GREY.alpha(0.28))
                .setSize(new V3(142, 24))
                .setOriginAndAlign(Relative.RIGHT)
                .setTooltip(I18N.BEESWARM_OVERLAY_POLLEN);

        setSpacing(16);
        setPos(defaultPos);
        setOriginAndAlign(Relative.TOP);
        addChild(honeyBlock, pollenBar);

        registerEvent(SocialsUpdateStateEvent.class, event -> {
            val opened = event.isCategoryOpened();
            if (wasCategoryOpened == opened) return;
            wasCategoryOpened = opened;

            SimpleAnimation.playOffset(
                    this,
                    opened ? new V3(0, 72) : new V3(0, 0),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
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
                        new V3(defaultPos.getX(), -getSize().getY()),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
            }
        });
    }

}
