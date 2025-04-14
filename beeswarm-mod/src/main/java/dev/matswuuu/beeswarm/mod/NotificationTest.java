package dev.matswuuu.beeswarm.mod;

import dev.matswuuu.beeswarm.mod.service.hud.notification.Notification;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.chat.ChatSend;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.renderer.contexts.PostOverlay;
import ru.cristalix.enginex.util.color.Palette;

@Component
public class NotificationTest implements Manager {

    Notification n = new Notification("[Совет] Если Вы не знаете, какие предметы могут выпадать с того или иного монстра, перейдите в профиль и откройте бестиарий. В нём указана вся информация о мобах и выпадающие предметы, а также шансы выпадения.", Palette.RED_LIGHT);


    @Override
    public void initialize() {
        Enginex.registerEvent(ChatSend.class, event -> {
            PostOverlay.remove(n);
            PostOverlay.add(n);
            System.out.println(Overlay.get().getChildren());
            Overlay.get().getElementById("bottom-right-binds").setEnabled(false);
        });
    }

}
