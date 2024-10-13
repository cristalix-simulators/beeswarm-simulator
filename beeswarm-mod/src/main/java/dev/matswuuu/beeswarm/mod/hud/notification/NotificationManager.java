package dev.matswuuu.beeswarm.mod.hud.notification;

import dev.matswuuu.beeswarm.ModTransferChannel;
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
public class NotificationManager implements Manager {

    VerticalLayout layout = new VerticalLayout(10);

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.SEND_NOTIFICATION,
                String.class, this::notify
        );
    }

    @Override
    public void initialize() {
        layout.setPos(new V3(-16, 0)).setOriginAndAlign(new V3(1, 0.76, 0));
        Overlay.add(layout);
    }

    private void notify(String message) {
        val notification = new Notification(message);
        layout.addChild(0, notification);

        Animation.play(notification, "play", 0.3, EasingFunc.EASE_OUT_BACK, (e, progress) ->
                e.setPosX(50 * (1 - progress)));

        Animation.play(notification, "waiting", 5, (e, p) -> {
            val children = layout.getChilds();
            val size = children.size();

            if ((p == 1) || ((size > 5 && children.indexOf(e) < size - 5))) {
                Animation.play(e, "play", 0.3, EasingFunc.EASE_IN_BACK, (e2, p2) -> {
                    e2.setPosX(50 * p2);
                    if (p2 == 1) layout.removeChild(e2);
                });

                Animation.stop(e, "waiting");
            }
        });
    }

}
