package dev.matswuuu.beeswarm.mod.listener.notification.cursor;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.hud.notification.cursor.CursorNotificationService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collection;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CursorNotificationListener implements MessageListener<String> {

    @AutowiredBean
    CursorNotificationService cursorNotificationService;

    @Override
    public Class<String> getObjectType() {
        return String.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SEND_CURSOR_MESSAGE;
    }

    @Override
    public boolean isCollectionListener() {
        return true;
    }

    @Override
    public void onCollectionReceived(ByteBufHandlerService context,
                                     Collection<String> object) {
        cursorNotificationService.send(object);
    }

}
