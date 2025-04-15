package dev.matswuuu.beeswarm.mod.hud.notification.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.mod.hud.notification.service.NotificationService;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.util.color.Palette;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NotificationListener implements MessageListener<String> {

    NotificationService notificationService;

    @Override
    public Class<String> getObjectType() {
        return String.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SEND_NOTIFICATION;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, String object) {
        notificationService.send(object, Palette.RED);
    }

}
