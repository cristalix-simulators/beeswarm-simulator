package dev.matswuuu.beeswarm.mod.hud.notification.element;

import dev.matswuuu.beeswarm.mod.element.hud.bind.container.BottomRightBindContainer;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import lombok.val;
import lombok.var;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.element.ProgressBarUpdateEvent;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

public class NotificationLayout extends VerticalLayout {

    public NotificationLayout() {
        setSpacing(14);
        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);

        registerEvent(SocialsUpdateStateEvent.class, event -> {
            val menuOpened = event.isMenuOpened();
            setPos(menuOpened ? new V3(-80, -36) : new V3(-4, -36));
        });
    }

    private int getMax() {
        val resolution = Enginex.getClientApi().resolution();
        val scaleFactor = resolution.getScaleFactor();
        return 7 - scaleFactor;
    }

    public void addNotification(Notification notification) {
        val bindsContainer = Overlay.get()
                .getElementById(BottomRightBindContainer.ID, BottomRightBindContainer.class);
        if (bindsContainer == null) return;
        bindsContainer.setCollapsed(true);

        val children = getChildren();
        if (children.isEmpty()) {
            SimpleAnimation.playPosition(
                    bindsContainer,
                    new V3(Math.abs(bindsContainer.getPos().getX()) + bindsContainer.getSize().getX(), -36),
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
                    .getElementById(BottomRightBindContainer.ID, BottomRightBindContainer.class);
            SimpleAnimation.playPosition(
                    bindsContainer,
                    Enginex.getGameSettings().isSocialsMenuOpened() ? new V3(-80, -36) : new V3(-4, -36),
                    Animation.DEFAULT_ANIMATION_SPEED,
                    Animation.DEFAULT_OUT_ANIMATION
            ).onComplete(e2 -> bindsContainer.setCollapsed(false));
        });
    }

}
