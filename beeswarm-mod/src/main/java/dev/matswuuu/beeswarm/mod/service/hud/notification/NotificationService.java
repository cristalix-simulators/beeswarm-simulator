package dev.matswuuu.beeswarm.mod.service.hud.notification;

import dev.matswuuu.beeswarm.mod.service.hud.notification.element.Notification;
import dev.matswuuu.beeswarm.mod.service.hud.notification.element.NotificationLayout;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.color.Color;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService implements Manager {

    NotificationLayout layout = new NotificationLayout();
    Map<String, Notification> notifications = new HashMap<>();

    @Override
    public void initialize() {
        PostOverlay.add(layout);
    }

    public void send(String message, Color color) {
        if (notifications.containsKey(message)) {
            val notification = notifications.get(message);
            notification.setCount(notification.getCount() + 1);
        } else {
            val notification = new Notification(message, color);
            layout.addNotification(notification);
            notifications.put(message, notification);
        }
    }

}
