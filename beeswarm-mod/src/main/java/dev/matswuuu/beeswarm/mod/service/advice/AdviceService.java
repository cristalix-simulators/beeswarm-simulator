package dev.matswuuu.beeswarm.mod.service.advice;

import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

public class AdviceService implements Manager {

    private CarvedRectangle createAdvice(String message,
                                         AdviceType type) {
        val text = new Text(message)
                .setPos(new V3(8, 8))
                .setAutoSkip(200);
        val progressBar = new ProgressBar()
                .setId("time-progress-bar")
                .setSize(new V3(198, 2))
                .setColor(Palette.WHITE.alpha(0))
                .setPos(new V3(0, -4))
                .setOriginAndAlign(Relative.BOTTOM);
        progressBar.getBar()
                .setColor(Palette.YELLOW)
                .setOriginAndAlign(Relative.CENTER);

        val advice = new CarvedRectangle()
                .setSize(new V3(210, text.getSize().getY() + 20))
                .setColor(type.getColor())
                .setPos(type.getPos())
                .setOrigin(type.getOrigin())
                .setAlign(type.getAlign())
                .addChild(text, progressBar);

        progressBar.setTimer(10_000);
        return advice;
    }

    public void showAdvice(String message, AdviceType type) {
        val advice = createAdvice(message, type);

        val currentGuiScreen = Enginex.getCurrentScreen();
        AbstractElement<?> container = currentGuiScreen == null ?
                Overlay.get() : currentGuiScreen;
        container.addChild(advice);

        val consumer = type.getAnimation();
        Animation.play(advice, "open", 0.15, consumer::accept);

        advice.getElementById("time-progress-bar")
                .registerEvent(ProgressBarTimerTickEvent.class, event -> {
                    if (event.getSeconds() != 0 ||
                            Animation.hasAnimation(advice, "close")) return;

                    Animation.play(advice, "close", 0.15, 0.4, (e, progress) ->
                            consumer.accept(e, 1 - progress)
                    ).onComplete(container::removeChild);
                });
    }

}
