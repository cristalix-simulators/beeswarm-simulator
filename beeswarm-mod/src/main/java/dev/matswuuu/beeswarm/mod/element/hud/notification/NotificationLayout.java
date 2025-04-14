package dev.matswuuu.beeswarm.mod.element.hud.notification;

import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.math.V3;

public class NotificationLayout extends VerticalLayout {

    public NotificationLayout() {
        setSpacing(10);
        setPos(new V3(-16, 0));
        setOriginAndAlign(new V3(1, 0.76, 0));
    }

    public void addNotification(Notification notification) {
        addChild(notification);

        Animation.play(notification, "play", 0.3, EasingFunc.EASE_OUT_BACK, (e, progress) ->
                e.setPosX(50 * (1 - progress)));

        Animation.play(notification, "waiting", 5, (e, p) -> {
            val children = getChildren();
            val size = children.size();

            if ((p == 1) || ((size > 5 && children.indexOf(e) < size - 5))) {
                Animation.play(e, "play", 0.3, EasingFunc.EASE_IN_BACK, (e2, p2) -> {
                    e2.setPosX(50 * p2);
                    if (p2 == 1) removeChild(e2);
                });

                Animation.stop(e, "waiting");
            }
        });
    }

}
