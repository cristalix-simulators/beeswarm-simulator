package dev.matswuuu.beeswarm.mod.service.hud.notification.element;

import dev.matswuuu.beeswarm.mod.element.hud.bind.container.BottomRightBindContainer;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.element.ProgressBarTimerTickEvent;
import ru.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class NotificationLayout extends VerticalLayout {

    private static final int MAX = 5;

    public NotificationLayout() {
        setSpacing(14);
        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);
    }

    public void addNotification(Notification notification) {
        val bindsContainer = Overlay.get()
                .getElementById(BottomRightBindContainer.ID, VerticalLayout.class);

        val children = getChildren();
        if (children.isEmpty()) {
            SimpleAnimation.playPosition(
                    bindsContainer,
                    new V3(-(4 + bindsContainer.getSize().getX()), -36),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        }

        addChild(notification);

        SimpleAnimation.playPosition(
                notification,
                new V3(-4, notification.getOffset().getY()),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_IN_ANIMATION
        );

        notification.getProgressBar().registerEvent(ProgressBarUpdateEvent.class, event -> {
            if (Animation.hasAnimation(notification, "simple_position")) return;

            val size = children.size();
            val index = children.indexOf(notification);
            if (event.getProgress() == 1 || ((size > MAX && index < size - MAX))) {
                removeNotification(notification);
            }
        });
    }

    public void removeNotification(Notification notification) {
        SimpleAnimation.playPosition(
                notification,
                new V3(notification.getSize().getX() + 4, notification.getOffset().getY()),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION
        ).onComplete(this::removeChild);

        if (!getChildren().isEmpty()) return;

        val bindsContainer = Overlay.get()
                .getElementById(BottomRightBindContainer.ID, VerticalLayout.class);
        SimpleAnimation.playPosition(
                bindsContainer,
                new V3(-4, -36),
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_IN_ANIMATION
        );
    }

}
