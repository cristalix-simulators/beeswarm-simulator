package dev.matswuuu.beeswarm.mod.hud.notification.element;

import dev.matswuuu.beeswarm.mod.element.hud.bind.container.BottomRightBindContainer;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.simple.SimpleAnimation;
import ru.cristalix.enginex.element.GuiScreenResize;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class NotificationLayout extends VerticalLayout {

    public NotificationLayout() {
        setSpacing(14);
        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);
    }

    private int getMax() {
        val resolution = Enginex.getClientApi().resolution();
        val scaleFactor = resolution.getScaleFactor();
        return 7 - scaleFactor;
    }

    public void addNotification(Notification notification) {
        val bindsContainer = Overlay.get()
                .getElementById(BottomRightBindContainer.ID, VerticalLayout.class);

        val children = getChildren();
        if (children.isEmpty()) {
            SimpleAnimation.playPosition(
                    bindsContainer,
                    new V3(4 + bindsContainer.getSize().getX(), -36),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        }

        addChild(notification);

        Animation.play(
                notification,
                "show",
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> e.setPosX((1 - progress) * (notification.getSize().getX() + 4))
        );

        val max = getMax();
        val count = children.size();
        if (count > max) {
            for (var i = 0; i < count - max; i++) {
                removeNotification((Notification) children.get(i));
            }
        }

        notification.getProgressBar().registerEvent(ProgressBarUpdateEvent.class, event -> {
            if (event.getProgress() == 0) removeNotification(notification);
        });
    }

    public void removeNotification(Notification notification) {
        if (Animation.hasAnimation(notification, "hide")) return;

        Animation.stop(notification);
        Animation.play(
                notification,
                "hide",
                Animation.DEFAULT_ANIMATION_SPEED,
                Animation.DEFAULT_OUT_ANIMATION,
                (e, progress) -> e.setPosX(progress * (notification.getSize().getX() + 4))
        ).onComplete(e -> {
            removeChild(e);
            if (!getChildren().isEmpty()) return;

            val bindsContainer = Overlay.get()
                    .getElementById(BottomRightBindContainer.ID, VerticalLayout.class);
            SimpleAnimation.playPosition(
                    bindsContainer,
                    new V3(-4, -36),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            );
        });
    }

}
