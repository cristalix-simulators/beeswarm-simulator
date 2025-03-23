package dev.matswuuu.beeswarm.mod.service.hud.notification;

import dev.matswuuu.beeswarm.mod.element.hud.notification.Notification;
import dev.matswuuu.beeswarm.mod.element.hud.notification.NotificationLayout;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService implements Manager {

    NotificationLayout layout = new NotificationLayout();

    @Override
    public void initialize() {
        PostOverlay.add(layout);
    }

    public void send(String message) {
        layout.addNotification(new Notification(message));
    }

}
