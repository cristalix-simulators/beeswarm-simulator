package dev.matswuuu.beeswarm.mod.element.screen;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.enginex.util.sound.Sound;
import ru.cristalix.enginex.util.sound.SoundPlayer;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class BookScreen extends BindGuiScreen {

    Image leftButton;
    Image rightButton;
    Image backgroundElement;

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
                .setAlign(new V3(0.08, 0.786))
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
                .setAlign(new V3(0.884, 0.786))
                .addChild(rightButton);

        backgroundElement = new Image("book")
                .setSize(new V3(1058, 560))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(leftButtonContainer, rightButtonContainer);

        addChild(backgroundElement);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void scale(boolean hover, AbstractElement element) {
        Animation.stop(element, "scale");

        if (hover)
            Animation.play(element, "scale", 0.15, (e, progress) ->
                    element.setScale(1 + 0.04 * progress));
        else
            Animation.play(element, "scale", 0.15, (e, progress) ->
                    element.setScale(1 + 0.04 * (1 - progress)));
    }

    abstract protected void move(int index);

    abstract protected void clearElements();

    @Override
    public void open() {
        move(0);

        super.open();
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(0.5 + 0.5 * progress).setAlpha(progress));
        }
    }

    @Override
    public void close() {
        if (!Animation.hasAnimation(backgroundElement, "open-close")) {
            val modal = getTopOpenedModal();
            if (modal != null) modal.close();

            Animation.play(backgroundElement, "open-close", 0.15, (element, progress) ->
                    backgroundElement.setScale(1 - 0.5 * progress).setAlpha(1 - progress)
            ).onComplete(e -> super.close());
        }
    }

}
