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

        Animation.play(notification, "play", 0.3, EasingFunc.EASE_OUT_BACK, (e, progress) ->
                e.getPos().setX(50 * (1 - progress)));

        Animation.play(notification, "waiting", 5, (e, p) -> {
            val children = layout.getChilds();
            val size = children.size();

            if ((p == 1) || ((size > 5 && children.indexOf(e) < size - 5))) {
                Animation.play(e, "play", 0.3, EasingFunc.EASE_IN_BACK, (e2, p2) -> {
                    e2.getPos().setX(50 * p2);
                    if (p2 == 1) layout.removeChild(e2);
                });

                Animation.stop(e, "waiting");
            }
        });
    }

}
