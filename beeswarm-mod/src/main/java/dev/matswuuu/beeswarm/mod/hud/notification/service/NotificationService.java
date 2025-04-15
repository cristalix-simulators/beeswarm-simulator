package dev.matswuuu.beeswarm.mod.hud.notification.service;

import dev.matswuuu.beeswarm.mod.hud.notification.element.Notification;
import dev.matswuuu.beeswarm.mod.hud.notification.element.NotificationLayout;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.var;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService implements Manager {

    NotificationLayout layout = new NotificationLayout();

    @Override
    public void initialize() {
        layout.setOriginAndAlign(Relative.BOTTOM_RIGHT);
        PostOverlay.add(layout);
    }

    public void send(String message, Color color) {
        var notification = layout.getElementById(message, Notification.class);
        if (notification == null) {
            notification = new Notification(message, color);
            layout.addNotification(notification);
        } else {
            notification.setCount(notification.getCount() + 1);
        }
    }

}
