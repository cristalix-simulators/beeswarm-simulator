package org.matswuuu.utils.notification;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationManager implements InitializableManager {

    @Getter
    List<Notification> notifications = new ArrayList<>();
    VerticalLayout layout = new VerticalLayout(10);

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:notify", this::notify);

        layout.setPos(new V3(-10, 10))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        Overlay.add(layout);
    }

    private void notify(AdvancedModTransfer data) {
        val message = data.readString();
        val notification = new Notification(message);
        layout.addChild(0, notification);

        val offsetX = notification.getSize().getX() + 50;
        Animation.play(notification, "play", 0.3, EasingFunc.EASE_OUT_BACK, (e, progress) ->
                e.getPos().setX(offsetX * (1 - progress)));

        Animation.play(notification, "waiting", 5, (e1, p1) -> {
            val children = layout.getChilds();
            val size = children.size();

            if ((p1 == 1) || ((size > 5 && children.indexOf(e1) < size - 5))) {
                val clip = Animation.play(e1, "play", 0.3, EasingFunc.EASE_IN_BACK, (e2, p2) ->
                        e2.getPos().setX(offsetX * p2));
                clip.onComplete(this::remove);

                Animation.stop(e1, "waiting");
            }
        });

        notifications.add(new Notification(message));
        clearOld();
    }

    private void remove(AbstractElement element) {
        layout.removeChild(element);
        clearOld();
    }

    private void clearOld() {
        val max = 50;
        val size = notifications.size();
        if (size < max) return;

        val iterator = notifications.iterator();
        var i = max;
        while (i < size - max) {
            iterator.remove();
            i++;
        }
    }

}
