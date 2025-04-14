package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.service.hud.notification.Notification;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.color.Palette;

@Component
public class NotificationTest implements Manager {

    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            val n = new Notification("tetestsetset ets test estes tetse tsetete stestse tet", Palette.RED_LIGHT);
            Overlay.add(n);
        });
    }

}
