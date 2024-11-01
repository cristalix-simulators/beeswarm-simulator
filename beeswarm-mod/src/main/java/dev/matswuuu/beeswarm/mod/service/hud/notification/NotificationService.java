package dev.matswuuu.beeswarm.mod.service.hud.notification;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.element.hud.notification.Notification;
import dev.matswuuu.beeswarm.mod.element.hud.notification.NotificationLayout;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.animation.EasingFunc;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.math.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class NotificationService implements Manager {

    NotificationLayout layout = new NotificationLayout();

    @Override
    public void initialize() {
        Overlay.add(layout);
    }

    public void send(String message) {
        layout.addNotification(new Notification(message));
    }

}
