package dev.matswuuu.beeswarm.mod.listener.notification.cursor;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.service.hud.notification.cursor.CursorNotificationService;
import dev.matswuuu.beeswarm.mod.utils.NumberFormatter;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.MessageListener;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.Collection;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CursorNotificationListener implements MessageListener<AdvancedByteBuf> {

    CursorNotificationService cursorNotificationService;

    @Override
    public Class<AdvancedByteBuf> getObjectType() {
        return AdvancedByteBuf.class;
    }

    @Override
    public String getChannel() {
        return ModTransferChannel.SEND_CURSOR_MESSAGE;
    }

    @Override
    public void onReceived(ByteBufHandlerService context,
                           AdvancedByteBuf object) {
        val size = object.readInt();
        for (int i = 0; i < size; i++) {
            val messages = new ArrayList<String>();

            val pollen = object.readInt();
            if (pollen >= 1) {
                messages.add(String.format(I18NPattern.CURSOR_POLLEN_PATTERN, pollen));
            }

            val honey = object.readInt();
            if (honey >= 1) {
                messages.add(String.format(I18NPattern.CURSOR_HONEY_PATTERN, honey));
            }

            cursorNotificationService.send(messages);
        }
    }

}
