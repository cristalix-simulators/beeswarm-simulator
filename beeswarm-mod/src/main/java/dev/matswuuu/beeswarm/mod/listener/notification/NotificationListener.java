package dev.matswuuu.beeswarm.mod.listener.notification;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.hud.notification.NotificationService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class NotificationListener implements MessageListener<String> {

    @AutowiredBean
    NotificationService notificationService;

    @Override
    public Class<String> getObjectType() {
        return String.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SEND_NOTIFICATION;
    }

    @Override
    public void onReceived(ByteBufHandlerService context, String object) {
        notificationService.send(object);
    }

}
