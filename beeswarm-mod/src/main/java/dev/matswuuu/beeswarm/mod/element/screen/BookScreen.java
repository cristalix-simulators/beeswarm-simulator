package dev.matswuuu.beeswarm.mod.element.screen;

import dev.matswuuu.beeswarm.mod.utils.ScreenAnimationUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.AnimationClip;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.Container;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class BookScreen extends BindGuiScreen<Image> {

    Image leftButton;
    Image rightButton;

    @NonFinal
    int index;

    public BookScreen(int key) {
        super(key);

        leftButton = new Image("book_left")
                .setSize(new V3(46, 34))
                .setOriginAndAlign(Relative.CENTER);
        leftButton.registerEvent(MouseLeftReleaseEvent.class, event -> {
            SoundPlayer.play(Sound.RANDOM_CLICK);
            move(index - 1);
        });
        leftButton.registerEvent(HoverEvent.class,
                event -> scale(event.isHover(), leftButton));
        val leftButtonContainer = new Container()
                .setSize(new V3(50, 50))
                .setAlign(new V3(0.07, 0.812))
                .addChild(leftButton);

        rightButton = new Image("book_right")
                .setSize(new V3(46, 34))
                .setOriginAndAlign(Relative.CENTER);
        rightButton.registerEvent(MouseLeftReleaseEvent.class, event -> {
            SoundPlayer.play(Sound.RANDOM_CLICK);
            move(index + 1);
        });
        rightButton.registerEvent(HoverEvent.class,
                event -> scale(event.isHover(), rightButton));
        val rightButtonContainer = new Container()
                .setSize(new V3(50, 50))
                .setAlign(new V3(0.89, 0.812))
                .addChild(rightButton);

        rootElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(leftButtonContainer, rightButtonContainer);

        addChild(rootElement);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void scale(boolean hover, AbstractElement element) {
        Animation.play(element, "scale", 0.15, (e, progress) -> {
            if (!hover) progress = 1 - progress;
            e.setScale(1 + 0.04 * progress);
        });
    }

    abstract protected void move(int index);

    abstract protected void clearElements();

    @Override
    public void open() {
        move(0);

        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.13,
                EasingFunc.EASE_IN_CUBIC,
                (e, progress) -> e.setOriginAndAlign(new V3(0.5, 0.5 + 0.5 * (1 - progress))).setScale(progress)
        );
        ScreenAnimationUtil.openAnimated(this, rootElement, clip);
    }

    @Override
    public void close() {
        val clip = new AnimationClip<>(
                rootElement,
                ScreenAnimationUtil.OPEN_CLOSE_ID,
                0.13,
                EasingFunc.EASE_OUT_CUBIC,
                (e, progress) -> e.setOriginAndAlign(new V3(0.5, 0.5 + 0.5 * progress)).setScale(1 - progress)
        );
        ScreenAnimationUtil.closeAnimated(this, rootElement, clip);
    }

}
